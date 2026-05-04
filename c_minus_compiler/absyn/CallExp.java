package absyn;

public class CallExp extends Exp {
    public String func;
    public ArgList args;
    
    public CallExp(int row, int col, String func, ArgList args) {
        this.row = row;
        this.col = col;
        this.func = func;
        this.args = args;
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  // ONE parameter
        v.visit(this);
    }
}