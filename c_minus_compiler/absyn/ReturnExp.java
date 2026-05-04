package absyn;

public class ReturnExp extends Exp {
    public Exp exp;  // null if void return
    
    public ReturnExp(int row, int col, Exp exp) {
        this.row = row;
        this.col = col;
        this.exp = exp;
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  // ONE parameter
        v.visit(this);
    }
}