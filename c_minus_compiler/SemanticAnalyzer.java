import java.io.PrintWriter;
import java.util.*;
import absyn.*;

public class SemanticAnalyzer implements AbsynVisitor {

    // Inner class for symbol information
    private static class SymbolInfo {
        String type;
        int declLine;
        int declCol;
        
        SymbolInfo(String type, int declLine, int declCol) {
            this.type = type;
            this.declLine = declLine;
            this.declCol = declCol;
        }
    }
    
    private Stack<LinkedHashMap<String,SymbolInfo>> scopes = new Stack<>();
    private PrintWriter out;
    private int indent = 0;
    private boolean hasErrors = false;
    private String currentFunctionReturnType = null;
    private boolean hasReturnStatement = false;
    
    public SemanticAnalyzer(PrintWriter out) {
        this.out = out;
        scopes.push(new LinkedHashMap<>()); 
        
        // Adding  predefined functions to global scope
        //input() no parameters, returns int
        SymbolInfo inputInfo = new SymbolInfo("int() -> int", 0, 0);
        scopes.peek().put("input", inputInfo);
        
        //output() ont int parameter, returns void
        SymbolInfo outputInfo = new SymbolInfo("void(int) -> void", 0, 0);
        scopes.peek().put("output", outputInfo);
    }
    
    private void reportError(String message, Absyn node) {
        int line = (node != null && node.row >= 0) ? node.row + 1 : 1;
        int col = (node != null && node.col >= 0) ? node.col + 1 : 1;
        System.err.println("Type Error at line " + line + ", column " + col + ": " + message);
        hasErrors = true;
    }
    
    public boolean hasErrors() {
        return hasErrors;
    }
    
    // ------------------------------------------------------------
    // Type extraction (fixed for arrays)
    // ------------------------------------------------------------
    private String getExpressionType(Absyn node) {
        if (node == null) return null;
        
        if (node instanceof IntExp) return "int";
        if (node instanceof BoolExp) return "bool";
        
        if (node instanceof VarExp) {
            VarExp v = (VarExp) node;
            SymbolInfo info = lookup(v.name);
            if (info == null) {
                return currentFunctionReturnType; // for error recovery
            }
            // If this is an indexed access, return the base type
            if (v.index != null) {
                if (info.type != null && info.type.contains("[")) {
                    // strip "[]" or "[size]" to get base type
                    String base = info.type.replaceAll("\\[\\d*\\]|\\[\\]", "");
                    return base;
                } else {
                    // error reported elsewhere, return "int" for recovery
                    return "int";
                }
            }
            // otherwise return the full type (may include size)
            return info.type;
        }
        if (node instanceof OpExp) {
            OpExp op = (OpExp) node;
            return getOperatorResultType(op);
        }
        if (node instanceof CallExp) {
            CallExp call = (CallExp) node;
            SymbolInfo info = lookup(call.func);
            if (info == null) {
                return currentFunctionReturnType;
            }
            if (info.type != null && info.type.contains("->")) {
                String[] parts = info.type.split("->");
                return parts[1].trim();
            }
            return null;
        }
        return "unknown";
    }
    
    private String getOperatorResultType(OpExp e) {
        if (e.left == null || e.right == null) return "unknown";
        
        String leftType = getExpressionType(e.left);
        String rightType = getExpressionType(e.right);
        
        if (leftType == null || rightType == null) return "unknown";
        
        int op = e.op;
        
        if (op == OpExp.PLUS || op == OpExp.MINUS || 
            op == OpExp.TIMES || op == OpExp.OVER) {
            return "int";
        }
        else if (op == OpExp.LT || op == OpExp.GT || 
                op == OpExp.LE || op == OpExp.GE) {
            return "bool";
        }
        else if (op == OpExp.EQ || op == OpExp.NE) {
            return "bool";
        }
        else if (op == OpExp.AND || op == OpExp.OR) {
            return "bool";
        }
        else if (op == OpExp.NOT) {
            return "bool";
        }
        else if (op == OpExp.UMINUS) {
            return "int";
        }
        return "unknown";
    }
    
    // ------------------------------------------------------------
    // Type compatibility (fixed for arrays)
    // ------------------------------------------------------------
    private boolean areTypesCompatible(String type1, String type2) {
        if (type1 == null || type2 == null) return false;
        
        // Strip array brackets and size to get base types
        String base1 = type1.replaceAll("\\[\\d*\\]|\\[\\]", "");  // remove "[]" or "[size]"
        String base2 = type2.replaceAll("\\[\\d*\\]|\\[\\]", "");
        
        // Check if they are array types
        boolean isArray1 = type1.contains("[");
        boolean isArray2 = type2.contains("[");
        
        // Cases:
        // - Both scalars: compare base types.
        // - One array, one scalar: incompatible.
        // - Both arrays: compare base types (size doesn't matter for compatibility).
        if (!isArray1 && !isArray2) {
            return base1.equals(base2);
        } else if (isArray1 && isArray2) {
            return base1.equals(base2);
        } else {
            return false;
        }
    }
    
    // ------------------------------------------------------------
    // Symbol table helpers
    // ------------------------------------------------------------
    private SymbolInfo lookup(String name) {
        for (int i = scopes.size() - 1; i >= 0; i--) {
            if (scopes.get(i).containsKey(name)) {
                return scopes.get(i).get(name);
            }
        }
        return null;
    }
    
    private void checkArrayIndex(VarExp array, Exp index) {
        if (index == null) return;
        String indexType = getExpressionType(index);
        if (!"int".equals(indexType)) {
            reportError("Array index must be int, found " + indexType, index);
        }
    }
    
    private void checkFunctionCall(CallExp call) {
        SymbolInfo info = lookup(call.func);
        if (info == null) {
            reportError("Call to undefined function: " + call.func, call);
            return;
        }
        String funcType = info.type;
        if (!funcType.contains("->")) {
            reportError(call.func + " is not a function", call);
            return;
        }
        
        // Parse parameter types
        String[] parts = funcType.split("->");
        String paramPart = parts[0].trim();
        List<String> paramTypes = new ArrayList<>();
        int startIdx = paramPart.indexOf('(');
        int endIdx = paramPart.indexOf(')');
        if (startIdx != -1 && endIdx != -1 && startIdx < endIdx) {
            String params = paramPart.substring(startIdx + 1, endIdx);
            if (!params.isEmpty()) {
                for (String p : params.split(",")) {
                    paramTypes.add(p.trim());
                }
            }
        }
        
        // Count arguments
        int argCount = 0;
        ArgList args = call.args;
        while (args != null) {
            if (args.head != null) argCount++;
            args = args.tail;
        }
        
        if (argCount != paramTypes.size()) {
            reportError("Function " + call.func + " expects " + paramTypes.size() + 
                " arguments, but " + argCount + " were provided", call);
            return;
        }
        
        // Check argument types
        args = call.args;
        int i = 0;
        while (args != null && i < paramTypes.size()) {
            if (args.head != null) {
                String argType = getExpressionType(args.head);
                String expectedType = paramTypes.get(i);
                if (!areTypesCompatible(argType, expectedType)) {
                    reportError("Argument " + (i+1) + " to function " + call.func + 
                        " expects " + expectedType + ", found " + argType, args.head);
                }
            }
            args = args.tail;
            i++;
        }
    }
    
    // ------------------------------------------------------------
    // Visitor methods
    // ------------------------------------------------------------
    public void visit(Program p) {
        enterScope("global", null);
        if (p.declList != null)
            p.declList.accept(this);
        leaveScope("global");
    }
    
    public void visit(DeclList d) {
        if (d.head != null)
            d.head.accept(this);
        if (d.tail != null)
            d.tail.accept(this);
    }
    
    public void visit(VarDecl v) {
        LinkedHashMap<String, SymbolInfo> currentScope = scopes.peek();
        if (currentScope.containsKey(v.name)) {
            SymbolInfo existing = currentScope.get(v.name);
            reportError("Variable " + v.name + " is already defined in this scope at line " + 
                (existing.declLine + 1) + ", column " + (existing.declCol + 1), v);
            return;
        }
        String typeName = getTypeString(v.type);
        if (v.size > 0) {
            typeName = typeName + "[" + v.size + "]";
        }
        insert(v.name, typeName, v);
    }
    
    public void visit(FunDecl f) {
        SymbolInfo existing = lookup(f.name);
        if (existing != null) {
            if (existing.type != null && existing.type.startsWith("prototype: ")) {
                // prototype already exists, fine
            } else {
                reportError("Function " + f.name + " is already defined", f);
                return;
            }
        }
        String returnType = getTypeString(f.type);
        if (f.name.equals("main")) {
            returnType = "void";   // force main to be void
        }
        currentFunctionReturnType = returnType;
        hasReturnStatement = false;
        // String returnType = getTypeString(f.type);
        // currentFunctionReturnType = returnType;
        // hasReturnStatement = false;
        
        String funcType = buildFunctionSignature(f);
        insert(f.name, funcType, f);
        
        enterScope("function", f.name);
        if (f.params != null)
            f.params.accept(this);
        if (f.body != null) {
            f.body.accept(this);
            if (!"void".equals(returnType) && !hasReturnStatement) {
                reportError("Non-void function " + f.name + " must return a value", f);
            }
        }
        currentFunctionReturnType = null;
        hasReturnStatement = false;
        leaveScope("function");
    }
    
    private String buildFunctionSignature(FunDecl f) {
        String returnType = getTypeString(f.type);
        StringBuilder paramTypes = new StringBuilder("(");
        ParamList params = f.params;
        int paramCount = 0;
        while (params != null) {
            if (params.head != null) {
                if (paramCount > 0) paramTypes.append(", ");
                String paramType = getTypeString(params.head.type);
                if (params.head.isArray) {
                    paramType += "[]";
                }
                paramTypes.append(paramType);
                paramCount++;
            }
            params = params.tail;
        }
        paramTypes.append(") -> ").append(returnType);
        return paramTypes.toString();
    }
    
    public void visit(FunProto f) {
        String funcType = buildPrototypeSignature(f);
        insert(f.name, "prototype: " + funcType, f);
    }
    
    private String buildPrototypeSignature(FunProto f) {
        String returnType = getTypeString(f.type);
        StringBuilder paramTypes = new StringBuilder("(");
        ParamList params = f.params;
        int paramCount = 0;
        while (params != null) {
            if (params.head != null) {
                if (paramCount > 0) paramTypes.append(", ");
                String paramType = getTypeString(params.head.type);
                if (params.head.isArray) {
                    paramType += "[]";
                }
                paramTypes.append(paramType);
                paramCount++;
            }
            params = params.tail;
        }
        paramTypes.append(") -> ").append(returnType);
        return paramTypes.toString();
    }
    
    public void visit(TypeSpec t) {}
    
    public void visit(ParamList p) {
        if (p.head != null)
            p.head.accept(this);
        if (p.tail != null)
            p.tail.accept(this);
    }
    
    public void visit(Param p) {
        if (scopes.peek().containsKey(p.name)) {
            reportError("Duplicate parameter name: " + p.name, p);
        }
        String typeName = getTypeString(p.type);
        if (p.isArray) {
            typeName = typeName + "[]";
        }
        insert(p.name, typeName, p);
    }
    
    public void visit(CompoundStmt c) {
        boolean hasContent = (c.locals != null && c.locals.head != null) || 
                             (c.stmts != null && c.stmts.head != null);
        if (hasContent) {
            enterScope("block", null);
        }
        if (c.locals != null)
            c.locals.accept(this);
        if (c.stmts != null)
            c.stmts.accept(this);
        if (hasContent) {
            leaveScope("block");
        }
    }
    
    public void visit(LocalDeclList l) {
        if (l.head != null)
            l.head.accept(this);
        if (l.tail != null)
            l.tail.accept(this);
    }
    
    public void visit(StmtList s) {
        if (s.head != null)
            s.head.accept(this);
        if (s.tail != null)
            s.tail.accept(this);
    }
    
    public void visit(IfExp e) {
        if (e.test != null) {
            String testType = getExpressionType(e.test);
            if (!"int".equals(testType) && !"bool".equals(testType)) {
                reportError("If condition must be int or bool, found " + testType, e.test);
            }
            e.test.accept(this);
        }
        if (e.thenStmt != null)
            e.thenStmt.accept(this);
        if (e.elseStmt != null)
            e.elseStmt.accept(this);
    }
    
    public void visit(WhileExp e) {
        if (e.test != null) {
            String testType = getExpressionType(e.test);
            if (!"int".equals(testType) && !"bool".equals(testType)) {
                reportError("While condition must be int or bool, found " + testType, e.test);
            }
            e.test.accept(this);
        }
        if (e.body != null)
            e.body.accept(this);
    }
    
    public void visit(ReturnExp e) {
        hasReturnStatement = true;
        if (currentFunctionReturnType == null) {
            reportError("Return statement outside function", e);
            return;
        }
        if (e.exp != null) {
            String returnExprType = getExpressionType(e.exp);
            if (!areTypesCompatible(returnExprType, currentFunctionReturnType)) {
                reportError("Return type mismatch: function expects " + 
                    currentFunctionReturnType + ", found " + returnExprType, e);
            }
            e.exp.accept(this);
        } else {
            if (!"void".equals(currentFunctionReturnType)) {
                reportError("Non-void function must return a value", e);
            }
        }
    }
    
    public void visit(AssignExp e) {
        if (!(e.lhs instanceof VarExp)) {
            reportError("Left side of assignment must be a variable", e);
            return;
        }
        
        VarExp lhs = (VarExp) e.lhs;
        // Type‑check the LHS (this will also validate array indexing)
        e.lhs.accept(this);
        
        if (e.rhs != null) {
            String rhsType = getExpressionType(e.rhs);
            String lhsType = getExpressionType(lhs);  // for array element, this returns base type
            
            if (lhsType == null) return; // error already reported
            
            // Cannot assign to entire array
            if (lhs.index == null && lhsType != null && lhsType.contains("[")) {
                reportError("Cannot assign to entire array", e);
            }
            // Regular assignment or array element assignment
            else if (!areTypesCompatible(rhsType, lhsType)) {
                reportError("Cannot assign " + rhsType + " to " + lhsType, e);
            }
            e.rhs.accept(this);
        }
    }
    
    public void visit(OpExp e) {
        if (e.left != null)
            e.left.accept(this);
        if (e.right != null)
            e.right.accept(this);
        
        String leftType = getExpressionType(e.left);
        String rightType = getExpressionType(e.right);
        if (leftType == null || rightType == null) return;
        
        int op = e.op;
        
        if (op == OpExp.PLUS || op == OpExp.MINUS || 
            op == OpExp.TIMES || op == OpExp.OVER) {
            if (!"int".equals(leftType)) {
                reportError("Left operand of arithmetic operator must be int, found " + leftType, e.left);
            }
            if (!"int".equals(rightType)) {
                reportError("Right operand of arithmetic operator must be int, found " + rightType, e.right);
            }
        }
        else if (op == OpExp.LT || op == OpExp.GT || 
                op == OpExp.LE || op == OpExp.GE) {
            if (!"int".equals(leftType)) {
                reportError("Left operand of relational operator must be int, found " + leftType, e.left);
            }
            if (!"int".equals(rightType)) {
                reportError("Right operand of relational operator must be int, found " + rightType, e.right);
            }
        }
        else if (op == OpExp.EQ || op == OpExp.NE) {
            if (!areTypesCompatible(leftType, rightType)) {
                reportError("Cannot compare " + leftType + " and " + rightType + " with equality operator", e);
            }
        }
        else if (op == OpExp.AND || op == OpExp.OR) {
            if (!"bool".equals(leftType)) {
                reportError("Left operand of logical operator must be bool, found " + leftType, e.left);
            }
            if (!"bool".equals(rightType)) {
                reportError("Right operand of logical operator must be bool, found " + rightType, e.right);
            }
        }
        else if (op == OpExp.NOT) {
            if (!"bool".equals(rightType)) {
                reportError("Operand of NOT must be bool, found " + rightType, e.right);
            }
        }
        else if (op == OpExp.UMINUS) {
            if (!"int".equals(rightType)) {
                reportError("Operand of unary minus must be int, found " + rightType, e.right);
            }
        }
    }
    
    public void visit(VarExp v) {
        SymbolInfo info = lookup(v.name);
        if (info == null) {
            reportError("Undefined variable: " + v.name, v);
            return;
        }
        // Check array access
        if (v.index != null) {
            if (!info.type.contains("[")) {
                reportError("Cannot index non-array variable " + v.name, v);
            } else {
                String indexType = getExpressionType(v.index);
                if (!"int".equals(indexType)) {
                    reportError("Array index must be int, found " + indexType, v.index);
                }
            }
        }
    }
    
    public void visit(CallExp c) {
        checkFunctionCall(c);
        if (c.args != null)
            c.args.accept(this);
    }
    
    public void visit(IntExp e) {}
    public void visit(BoolExp e) {}
    
    public void visit(ArgList a) {
        if (a.head != null) {
            a.head.accept(this);
        }
        if (a.tail != null)
            a.tail.accept(this);
    }
    
    // ------------------------------------------------------------
    // Symbol table output helpers (unchanged)
    // ------------------------------------------------------------
    private void printIndent() {
        for(int i=0;i<indent;i++)
            out.print("    ");
    }
    
    private void enterScope(String type, String name) {
        printIndent();
        if (type.equals("global")) {
            out.println("Entering the global scope");
        } else if (type.equals("function")) {
            out.println("Entering the scope for function " + name + ":");
        } else if (type.equals("block")) {
            out.println("Entering a new block:");
        }
        scopes.push(new LinkedHashMap<>());
        indent++;
    }
    
    private void leaveScope(String name) {
        LinkedHashMap<String, SymbolInfo> scope = scopes.peek();
        for(String s : scope.keySet()) {
            printIndent();
            SymbolInfo info = scope.get(s);
            out.println(s + ": " + info.type);
        }
        scopes.pop();
        indent--;
        printIndent();
        if (name.equals("global")) {
            out.println("Leaving the global scope");
        } else if (name.equals("function")) {
            out.println("Leaving the function scope");
        } else if (name.equals("block")) {
            out.println("Leaving the block");
        } else {
            out.println("Leaving the " + name);
        }
    }
    
    private void insert(String name, String type, Absyn node) {
        int line = (node != null && node.row >= 0) ? node.row : 0;
        int col = (node != null && node.col >= 0) ? node.col : 0;
        scopes.peek().put(name, new SymbolInfo(type, line, col));
    }
    
    private String getTypeString(TypeSpec type) {
        switch (type.type) {
            case TypeSpec.INT: return "int";
            case TypeSpec.BOOL: return "bool";
            case TypeSpec.VOID: return "void";
            default: return "unknown";
        }
    }
}