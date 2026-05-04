package absyn;

public class IntExp extends Exp {
    public String value;
    public int intValue;
    
    public IntExp(int row, int col, String value) {
        this.row = row;
        this.col = col;
        this.value = value;
        this.intValue = Integer.parseInt(value);
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  // ONE parameter
        v.visit(this);
    }
}