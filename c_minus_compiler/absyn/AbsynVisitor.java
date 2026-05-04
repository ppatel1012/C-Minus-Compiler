package absyn;

public interface AbsynVisitor {
    public void visit(Program program);
    public void visit(DeclList declList);
    public void visit(VarDecl varDecl);
    public void visit(FunDecl funDecl);
    public void visit(FunProto funProto);
    public void visit(TypeSpec typeSpec);
    public void visit(Param param);
    public void visit(ParamList paramList);
    public void visit(CompoundStmt compoundStmt);
    public void visit(LocalDeclList localDeclList);
    public void visit(StmtList stmtList);
    public void visit(VarExp varExp);
    public void visit(AssignExp assignExp);
    public void visit(OpExp opExp);
    public void visit(IfExp ifExp);
    public void visit(WhileExp whileExp);
    public void visit(ReturnExp returnExp);
    public void visit(CallExp callExp);
    public void visit(IntExp intExp);
    public void visit(BoolExp boolExp);
    public void visit(ArgList argList);
}