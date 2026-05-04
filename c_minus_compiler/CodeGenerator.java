/*
Created by: fatima
File Name: CodeGenerator.java
*/

import java.io.PrintWriter;
import absyn.*;
import java.util.*;

public class CodeGenerator implements AbsynVisitor {
    // Instruction Memory Parameters
    int emitLoc = 0;
    int highEmitLoc = 0;

    // Program Execution Parameters
    int pc = 7;
    int mainEntry;
    int globalOffset = 0;
    int gp = 6;
    int frameOffset = 0;
    int fp = 5;
    int retFO = -1;
    int initFO = -2;
    int ac = 0;
    int ac1 = 1;

    // Store I/O routine addresses
    private int inputRoutineAddr = -1;
    private int outputRoutineAddr = -1;

    // Variable tracking
    private Map<String, Integer> globalOffsets = new HashMap<>();
    private Map<String, Integer> varOffsets = new HashMap<>();
    private Map<String, Integer> paramOffsets = new HashMap<>();
    private Map<String, Integer> funcAddresses = new HashMap<>();
    private int globalDataSize = 0;

    // Current function context
    private String currentFunction = "";

    // Temporary stack pointer – starts at -4 (safe, below return address)
    private int tempPtr = -8;

    private PrintWriter out;

    public CodeGenerator(PrintWriter out) {
        this.out = out;
    }

    void emitRO(String op, int r, int s, int t, String c) {
        out.printf("%3d: %5s %d,%d,%d \t%s\n", emitLoc, op, r, s, t, c);
        ++emitLoc;
        if (highEmitLoc < emitLoc) highEmitLoc = emitLoc;
    }

    void emitRM(String op, int r, int d, int s, String c) {
        out.printf("%3d: %5s %d,%d(%d) \t%s\n", emitLoc, op, r, d, s, c);
        ++emitLoc;
        if (highEmitLoc < emitLoc) highEmitLoc = emitLoc;
    }

    void emitRM_Abs(String op, int r, int a, String c) {
        out.printf("%3d: %5s %d,%d(%d) \t%s\n", emitLoc, op, r, a - (emitLoc + 1), pc, c);
        ++emitLoc;
        if (highEmitLoc < emitLoc) highEmitLoc = emitLoc;
    }

    int emitSkip(int distance) {
        int i = emitLoc;
        emitLoc += distance;
        if (highEmitLoc < emitLoc) highEmitLoc = emitLoc;
        return i;
    }

    void emitComment(String c) {
        out.printf("* %s\n", c);
    }

    void emitBackup(int loc) {
        if (loc > highEmitLoc) emitComment("BUG in emitBackup");
        emitLoc = loc;
    }

    void emitRestore() {
        emitLoc = highEmitLoc;
    }

    // Temporary stack helpers
    private int pushTemp() {
        int slot = tempPtr;
        tempPtr--;
        return slot;
    }

    private void popTemp() {
        tempPtr++;
    }

    // Collect global variables
    private void collectGlobals(DeclList d) {
        if (d == null) return;
        if (d.head instanceof VarDecl) {
            VarDecl v = (VarDecl) d.head;
            globalOffsets.put(v.name, globalDataSize);
            globalDataSize++;
        }
        collectGlobals(d.tail);
    }

    public void visit(Program p) {
        collectGlobals(p.declList);

        emitComment("C-Minus Compilation to TM Code");
        emitComment("File: ");
        emitComment("Standard prelude");
        emitRM("LD", gp, 0, ac, "load gp with maxaddress");
        emitRM("LDA", fp, 0, gp, "copy gp to fp");
        emitRM("ST", ac, 0, ac, "clear location 0");

        int savedLoc = emitSkip(1);

        emitComment("Jump around i/o routines here");
        emitComment("Code for input routine");
        inputRoutineAddr = emitLoc;
        emitRM("ST", ac, retFO, fp, "store return");
        emitRO("IN", ac, 0, 0, "input");
        emitRM("LD", pc, retFO, fp, "return to caller");

        emitComment("Code for output routine");
        outputRoutineAddr = emitLoc;
        emitRM("ST", ac, retFO, fp, "store return");
        emitRM("LD", ac, initFO, fp, "load output value");
        emitRO("OUT", ac, 0, 0, "output");
        emitRM("LD", pc, retFO, fp, "return to caller");

        int savedLoc2 = emitSkip(0);

        emitBackup(savedLoc);
        emitRM_Abs("LDA", pc, savedLoc2, "jump around i/o code");
        emitRestore();
        emitComment("End of standard prelude.");

        if (p.declList != null) {
            p.declList.accept(this);
        }

        // Standard finale – exactly as in target factorial
        emitComment("Standard finale");
        emitRM("ST", fp, 0, fp, "push ofp");
        emitRM("LDA", fp, 0, fp, "push frame");
        emitRM("LDA", ac, 1, pc, "load ac with ret ptr");
        emitRM_Abs("LDA", pc, mainEntry, "jump to main loc");
        emitRM("LD", fp, 0, fp, "pop frame");

        emitComment("End of execution");
        emitRO("HALT", ac, 0, 0, "");
    }

    public void visit(DeclList d) {
        if (d == null) return;
        if (d.head != null) d.head.accept(this);
        if (d.tail != null) d.tail.accept(this);
    }

    public void visit(VarDecl v) {
        if (currentFunction.isEmpty()) {
            emitComment("global var: " + v.name);
            emitComment("<- vardecl");
        } else {
            varOffsets.put(v.name, frameOffset);
            frameOffset--;
            emitComment("processing local var: " + v.name);
        }
    }

    public void visit(FunDecl f) {
        emitComment("processing function: " + f.name);
        emitComment("jump around function body here");

        int savedLoc = emitSkip(1);
        int funcStart = emitLoc;
        funcAddresses.put(f.name, funcStart);
        if (f.name.equals("main")) mainEntry = funcStart;

        // Store return address (provided by caller)
        emitRM("ST", ac, retFO, fp, "store return");

        // Callee does not allocate a new frame – the caller already did.
        // The saved old FP is at 0(FP) because caller did ST 5, -4(5) before LDA 5, -4(5)
        // So we can restore it later.

        currentFunction = f.name;
        int savedFrameOffset = frameOffset;

        // Count parameters
        int paramCount = 0;
        if (f.params != null) {
            ParamList p = f.params;
            while (p != null) {
                if (p.head != null) paramCount++;
                p = p.tail;
            }
        }

        // Set parameter offsets (relative to the new FP)
        int paramOffset = -2;
        if (f.params != null) {
            ParamList p = f.params;
            while (p != null) {
                if (p.head != null) {
                    paramOffsets.put(p.head.name, paramOffset);
                    paramOffset--;
                }
                p = p.tail;
            }
        }

        // Start locals after parameters
        frameOffset = -2 - paramCount;

        // Reset temporary stack for this function
        int savedTempPtr = tempPtr;
        tempPtr = -8;

        if (f.body != null) f.body.accept(this);

        // Epilogue: restore old FP (stored at 0(FP)) and return
        emitRM("LD", fp, 0, fp, "restore old FP");
        emitRM("LD", pc, retFO, fp, "return to caller");

        int savedLoc2 = emitSkip(0);
        emitBackup(savedLoc);
        emitRM_Abs("LDA", pc, savedLoc2, "jumped around function body");
        emitRestore();

        frameOffset = savedFrameOffset;
        currentFunction = "";
        varOffsets.clear();
        paramOffsets.clear();
        tempPtr = savedTempPtr;

        emitComment("<- fundecl");
    }

    public void visit(CompoundStmt c) {
        emitComment("-> compound statement");

        Map<String, Integer> savedVarOffsets = new HashMap<>(varOffsets);
        int savedFrameOffset = frameOffset;
        int savedTempPtr = tempPtr;

        // Process local declarations
        if (c.locals != null) {
            LocalDeclList current = c.locals;
            while (current != null) {
                if (current.head != null) {
                    varOffsets.put(current.head.name, frameOffset);
                    frameOffset--;
                }
                current = current.tail;
            }
        }

        if (c.locals != null) c.locals.accept(this);
        if (c.stmts != null) c.stmts.accept(this);

        varOffsets.clear();
        varOffsets.putAll(savedVarOffsets);
        frameOffset = savedFrameOffset;
        tempPtr = savedTempPtr;

        emitComment("<- compound statement");
    }

    public void visit(StmtList s) {
        if (s == null) return;
        if (s.head != null) s.head.accept(this);
        if (s.tail != null) s.tail.accept(this);
    }

    public void visit(IfExp e) {
        emitComment("-> if");

        if (e.test != null) e.test.accept(this);

        int jumpToElse = emitSkip(1);

        if (e.thenStmt != null) e.thenStmt.accept(this);

        int jumpToEnd = emitSkip(1);

        int elseLoc = emitLoc;
        if (e.elseStmt != null) e.elseStmt.accept(this);
        int endLoc = emitLoc;

        emitBackup(jumpToElse);
        int offset = elseLoc - jumpToElse - 1;
        emitRM("JEQ", ac, offset, pc, "if: jmp to else");

        emitBackup(jumpToEnd);
        offset = endLoc - jumpToEnd - 1;
        emitRM("LDA", pc, offset, pc, "jmp to end");

        emitRestore();
        emitComment("<- if");
    }

    public void visit(ReturnExp e) {
        emitComment("-> return");
        if (e.exp != null) e.exp.accept(this);
        emitRM("LD", pc, retFO, fp, "return to caller");
        emitComment("<- return");
    }

    public void visit(AssignExp e) {
        emitComment("-> op");

        if (e.lhs instanceof VarExp) {
            VarExp v = (VarExp) e.lhs;
            emitComment("-> id");
            emitComment("looking up id: " + v.name);

            Integer offset = varOffsets.get(v.name);
            if (offset != null) {
                emitRM("LDA", ac, offset, fp, "load id address");
            } else {
                Integer paramOffset = paramOffsets.get(v.name);
                if (paramOffset != null) {
                    emitRM("LDA", ac, paramOffset, fp, "load id address");
                } else {
                    Integer globalOffset = globalOffsets.get(v.name);
                    if (globalOffset != null) {
                        emitRM("LDA", ac, globalOffset, gp, "load id address");
                    }
                }
            }
            emitComment("<- id");

            int addrSlot = pushTemp();
            emitRM("ST", ac, addrSlot, fp, "op: push left");

            if (e.rhs != null) e.rhs.accept(this);

            emitRM("LD", ac1, addrSlot, fp, "op: load left");
            emitRM("ST", ac, 0, ac1, "assign: store value");

            popTemp();
        }
        emitComment("<- op");
    }

    public void visit(IntExp e) {
        emitComment("-> constant");
        int intValue = Integer.parseInt(e.value);
        emitRM("LDC", ac, intValue, 0, "load const");
        emitComment("<- constant");
    }

    public void visit(VarExp v) {
        emitComment("-> id");
        emitComment("looking up id: " + v.name);

        Integer offset = varOffsets.get(v.name);
        if (offset != null) {
            emitRM("LD", ac, offset, fp, "load local value");
        } else {
            Integer paramOffset = paramOffsets.get(v.name);
            if (paramOffset != null) {
                emitRM("LD", ac, paramOffset, fp, "load param value");
            } else {
                Integer globalOffset = globalOffsets.get(v.name);
                if (globalOffset != null) {
                    emitRM("LD", ac, globalOffset, gp, "load global value");
                }
            }
        }
        emitComment("<- id");
    }

    public void visit(OpExp e) {
        emitComment("-> op");

        int leftSlot = pushTemp();
        if (e.left != null) e.left.accept(this);
        emitRM("ST", ac, leftSlot, fp, "op: push left");

        if (e.right != null) e.right.accept(this);
        emitRM("LD", ac1, leftSlot, fp, "op: load left");

        switch (e.op) {
            case OpExp.PLUS:
                emitRO("ADD", ac, ac1, ac, "op +");
                break;
            case OpExp.MINUS:
                emitRO("SUB", ac, ac1, ac, "op -");
                break;
            case OpExp.TIMES:
                emitRO("MUL", ac, ac1, ac, "op *");
                break;
            case OpExp.OVER:
                emitRO("DIV", ac, ac1, ac, "op /");
                break;

            case OpExp.EQ:
                emitRO("SUB", ac, ac1, ac, "op ==");
                emitRM("JEQ", ac, 2, pc, "br if true");
                emitRO("LDC", ac, 0, 0, "false case");
                emitRM("LDA", pc, 1, pc, "unconditional jmp");
                emitRO("LDC", ac, 1, 0, "true case");
                break;
            case OpExp.LT:
                emitRO("SUB", ac, ac1, ac, "op <");
                emitRM("JLT", ac, 2, pc, "br if true");
                emitRO("LDC", ac, 0, 0, "false case");
                emitRM("LDA", pc, 1, pc, "unconditional jmp");
                emitRO("LDC", ac, 1, 0, "true case");
                break;
            case OpExp.GT:
                emitRO("SUB", ac, ac1, ac, "op >");
                emitRM("JGT", ac, 2, pc, "br if true");
                emitRO("LDC", ac, 0, 0, "false case");
                emitRM("LDA", pc, 1, pc, "unconditional jmp");
                emitRO("LDC", ac, 1, 0, "true case");
                break;
            case OpExp.LE:
                emitRO("SUB", ac, ac1, ac, "op <=");
                emitRM("JLE", ac, 2, pc, "br if true");
                emitRO("LDC", ac, 0, 0, "false case");
                emitRM("LDA", pc, 1, pc, "unconditional jmp");
                emitRO("LDC", ac, 1, 0, "true case");
                break;
            case OpExp.GE:
                emitRO("SUB", ac, ac1, ac, "op >=");
                emitRM("JGE", ac, 2, pc, "br if true");
                emitRO("LDC", ac, 0, 0, "false case");
                emitRM("LDA", pc, 1, pc, "unconditional jmp");
                emitRO("LDC", ac, 1, 0, "true case");
                break;
            case OpExp.NE:
                emitRO("SUB", ac, ac1, ac, "op !=");
                emitRM("JNE", ac, 2, pc, "br if true");
                emitRO("LDC", ac, 0, 0, "false case");
                emitRM("LDA", pc, 1, pc, "unconditional jmp");
                emitRO("LDC", ac, 1, 0, "true case");
                break;
        }

        popTemp();
        emitComment("<- op");
    }

    public void visit(WhileExp e) {
        emitComment("-> while");

        int testLoc = emitLoc;

        if (e.test != null) e.test.accept(this);

        int jumpToEnd = emitSkip(1);

        if (e.body != null) e.body.accept(this);

        int backOffset = testLoc - emitLoc - 1;
        emitRM("LDA", pc, backOffset, pc, "loop back");

        int endLoc = emitLoc;
        emitBackup(jumpToEnd);
        int offset = endLoc - jumpToEnd - 1;
        emitRM("JEQ", ac, offset, pc, "jump to end if false");

        emitRestore();
        emitComment("<- while");
    }

    public void visit(CallExp e) {
        emitComment("-> call of function: " + e.func);

        List<Exp> argList = new ArrayList<>();
        ArgList args = e.args;
        while (args != null) {
            if (args.head != null) argList.add(args.head);
            args = args.tail;
        }

        int frameOffsetForCall;   // offset for ST/LDA in the caller
        int firstArgOffset;       // offset for first argument

        if (e.func.equals("input")) {
            // input has no arguments
            frameOffsetForCall = -5;
            firstArgOffset = 0; // not used
        } else if (e.func.equals("output")) {
            // output takes one argument
            frameOffsetForCall = -4;
            firstArgOffset = -6;
        } else {
            // user function – use same convention as output
            frameOffsetForCall = -4;
            firstArgOffset = -6;
        }

        // Push arguments (only for output and user functions)
        if (!e.func.equals("input")) {
            for (int i = 0; i < argList.size(); i++) {
                argList.get(i).accept(this);
                int argOffset = firstArgOffset - i;
                emitRM("ST", ac, argOffset, fp, "store arg val");
            }
        }

        // Caller sets up a new frame
        emitRM("ST", fp, frameOffsetForCall, fp, "push ofp");
        emitRM("LDA", fp, frameOffsetForCall, fp, "push frame");

        // Load return address and jump
        emitRM("LDA", ac, 1, pc, "load ac with ret ptr");
        if (e.func.equals("input")) {
            emitRM_Abs("LDA", pc, inputRoutineAddr, "jump to input routine");
        } else if (e.func.equals("output")) {
            emitRM_Abs("LDA", pc, outputRoutineAddr, "jump to output routine");
        } else {
            Integer targetAddr = funcAddresses.get(e.func);
            if (targetAddr != null) {
                emitRM_Abs("LDA", pc, targetAddr, "jump to fun loc");
            }
        }

        // Restore caller's frame after return
        emitRM("LD", fp, 0, fp, "pop frame");
        emitComment("<- call");
    }

    // Required stubs
    public void visit(FunProto f) {}
    public void visit(TypeSpec t) {}
    public void visit(ParamList p) {}
    public void visit(Param p) {}
    public void visit(LocalDeclList l) {}
    public void visit(BoolExp e) {}
    public void visit(ArgList a) {}
}