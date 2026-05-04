package absyn;

public class WhileExp extends Exp {
    public Exp test;
    public Stmt body;
    
    public WhileExp(int row, int col, Exp test, Stmt body) {
        this.row = row;
        this.col = col;
        this.test = test;
        this.body = body;
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  // ONE parameter
        v.visit(this);
    }
}