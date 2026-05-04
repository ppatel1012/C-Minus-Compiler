package absyn;

public class BoolExp extends Exp {
    public boolean value;
    
    public BoolExp(int row, int col, String value) {
        this.row = row;
        this.col = col;
        this.value = Boolean.parseBoolean(value);
    }
    
    public BoolExp(int row, int col, boolean value) {
        this.row = row;
        this.col = col;
        this.value = value;
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  // ONE parameter
        v.visit(this);
    }
}