package absyn;

public class CompoundStmt extends Stmt {
    public LocalDeclList locals;
    public StmtList stmts;
    
    public CompoundStmt(LocalDeclList locals, StmtList stmts) {
        this.locals = locals;
        this.stmts = stmts;
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  // ONE parameter
        v.visit(this);
    }
}