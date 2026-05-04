package absyn;

public class IfExp extends Exp {
    public Exp test;
    public Stmt thenStmt;
    public Stmt elseStmt;  // null if no else
    
    public IfExp(int row, int col, Exp test, Stmt thenStmt, Stmt elseStmt) {
        this.row = row;
        this.col = col;
        this.test = test;
        this.thenStmt = thenStmt;
        this.elseStmt = elseStmt;
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  // ONE parameter
        v.visit(this);
    }
}