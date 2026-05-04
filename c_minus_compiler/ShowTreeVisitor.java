


/*
  Created by: FATIMA
  File Name: TreeVisitor.java
  this class is used to print the abstract syntax tree in a readable format for debugging purposes.
  It implements the AbsynVisitor interface and provides a visit method for each type of AST node.
  The visit methods use indentation to show the structure of the tree and print relevant information about each node.
*/

//package absyn;
import java.io.PrintWriter;
import absyn.*;

public class ShowTreeVisitor implements AbsynVisitor {

    private int indent = 0;
    private PrintWriter out;

    public ShowTreeVisitor(PrintWriter out) {
        this.out = out;
    }

    private void indent() {
        for (int i = 0; i < indent; i++)
            out.print("  ");
    }

    private void printWithIndent(String s) {
        indent();
        out.println(s);
    }

    @Override
    public void visit(Program program) {
        printWithIndent("Program");
        indent += 1;
        if (program.declList != null)
            program.declList.accept(this);
        indent -= 1;
    }

    @Override
    public void visit(DeclList declList) {
        if (declList.head != null)
            declList.head.accept(this);
        if (declList.tail != null)
            declList.tail.accept(this);
    }

    public void visit(Decl decl) {
    }

    @Override
    public void visit(VarDecl varDecl) {
        printWithIndent("VarDecl: " + varDecl.name +
                (varDecl.size > 0 ? "[" + varDecl.size + "]" : ""));
        indent += 1;
        if (varDecl.type != null)
            varDecl.type.accept(this);
        indent -= 1;
    }

    @Override
    public void visit(FunDecl funDecl) {
        printWithIndent("FunDecl: " + funDecl.name);
        indent += 1;

        if (funDecl.type != null) {
            printWithIndent("Return Type:");
            indent += 1;
            funDecl.type.accept(this);
            indent -= 1;
        }

        if (funDecl.params != null) {
            printWithIndent("Parameters:");
            indent += 1;
            funDecl.params.accept(this);
            indent -= 1;
        }

        if (funDecl.body != null) {
            printWithIndent("Body:");
            indent += 1;
            funDecl.body.accept(this);
            indent -= 1;
        }

        indent -= 1;
    }

    @Override
    public void visit(FunProto funProto) {
        printWithIndent("FunProto: " + funProto.name);
        indent += 1;

        if (funProto.type != null)
            funProto.type.accept(this);

        if (funProto.params != null) {
            printWithIndent("Parameters:");
            indent += 1;
            funProto.params.accept(this);
            indent -= 1;
        }

        indent -= 1;
    }

    @Override
    public void visit(TypeSpec typeSpec) {
        String typeName = "";
        switch (typeSpec.type) {
            case TypeSpec.INT: typeName = "int"; break;
            case TypeSpec.BOOL: typeName = "bool"; break;
            case TypeSpec.VOID: typeName = "void"; break;
        }
        printWithIndent("Type: " + typeName);
    }

    @Override
    public void visit(ParamList paramList) {
        if (paramList.head != null)
            paramList.head.accept(this);
        if (paramList.tail != null)
            paramList.tail.accept(this);
    }

    @Override
    public void visit(Param param) {
        printWithIndent("Param: " + param.name + (param.isArray ? "[]" : ""));
        indent += 1;
        if (param.type != null)
            param.type.accept(this);
        indent -= 1;
    }

    @Override
    public void visit(CompoundStmt compoundStmt) {
        printWithIndent("CompoundStmt");
        indent += 1;

        if (compoundStmt.locals != null) {
            printWithIndent("Local Declarations:");
            indent += 1;
            compoundStmt.locals.accept(this);
            indent -= 1;
        }

        if (compoundStmt.stmts != null) {
            printWithIndent("Statements:");
            indent += 1;
            compoundStmt.stmts.accept(this);
            indent -= 1;
        }

        indent -= 1;
    }

    @Override
    public void visit(LocalDeclList localDeclList) {
        if (localDeclList.head != null)
            localDeclList.head.accept(this);
        if (localDeclList.tail != null)
            localDeclList.tail.accept(this);
    }

    @Override
    public void visit(StmtList stmtList) {
        if (stmtList.head != null)
            stmtList.head.accept(this);
        if (stmtList.tail != null)
            stmtList.tail.accept(this);
    }

    public void visit(Stmt stmt) {
    }

    @Override
    public void visit(IfExp ifExp) {
        printWithIndent("IfExp");
        indent += 1;

        if (ifExp.test != null) {
            printWithIndent("Condition:");
            indent += 1;
            ifExp.test.accept(this);
            indent -= 1;
        }

        if (ifExp.thenStmt != null) {
            printWithIndent("Then:");
            indent += 1;
            ifExp.thenStmt.accept(this);
            indent -= 1;
        }

        if (ifExp.elseStmt != null) {
            printWithIndent("Else:");
            indent += 1;
            ifExp.elseStmt.accept(this);
            indent -= 1;
        }

        indent -= 1;
    }

    @Override
    public void visit(WhileExp whileExp) {
        printWithIndent("WhileExp");
        indent += 1;

        if (whileExp.test != null) {
            printWithIndent("Condition:");
            indent += 1;
            whileExp.test.accept(this);
            indent -= 1;
        }

        if (whileExp.body != null) {
            printWithIndent("Body:");
            indent += 1;
            whileExp.body.accept(this);
            indent -= 1;
        }

        indent -= 1;
    }

    @Override
    public void visit(ReturnExp returnExp) {
        printWithIndent("ReturnExp");
        if (returnExp.exp != null) {
            indent += 1;
            returnExp.exp.accept(this);
            indent -= 1;
        }
    }

    @Override
    public void visit(AssignExp assignExp) {
        printWithIndent("AssignExp");
        indent += 1;

        if (assignExp.lhs != null) {
            printWithIndent("Left:");
            indent += 1;
            assignExp.lhs.accept(this);
            indent -= 1;
        }

        if (assignExp.rhs != null) {
            printWithIndent("Right:");
            indent += 1;
            assignExp.rhs.accept(this);
            indent -= 1;
        }

        indent -= 1;
    }

    @Override
    public void visit(OpExp opExp) {
        printWithIndent("OpExp: " + opExp.op);
        indent += 1;

        if (opExp.left != null)
            opExp.left.accept(this);

        if (opExp.right != null)
            opExp.right.accept(this);

        indent -= 1;
    }

    @Override
    public void visit(VarExp varExp) {
        printWithIndent("VarExp: " + varExp.name);
        if (varExp.index != null) {
            indent += 1;
            printWithIndent("Index:");
            indent += 1;
            varExp.index.accept(this);
            indent -= 2;
        }
    }

    @Override
    public void visit(CallExp callExp) {
        printWithIndent("CallExp: " + callExp.func);
        if (callExp.args != null) {
            indent += 1;
            printWithIndent("Arguments:");
            indent += 1;
            callExp.args.accept(this);
            indent -= 2;
        }
    }

    @Override
    public void visit(IntExp intExp) {
        printWithIndent("IntExp: " + intExp.value);
    }

    @Override
    public void visit(BoolExp boolExp) {
        printWithIndent("BoolExp: " + boolExp.value);
    }

    @Override
    public void visit(ArgList argList) {
        if (argList.head != null)
            argList.head.accept(this);
        if (argList.tail != null)
            argList.tail.accept(this);
    }
}