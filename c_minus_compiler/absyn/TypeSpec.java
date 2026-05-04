package absyn;

public class TypeSpec extends Absyn {
    public static final int INT = 0;
    public static final int BOOL = 1;
    public static final int VOID = 2;
    
    public int type;
    
    public TypeSpec(int type) {
        this.type = type;
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  // ONE parameter
        v.visit(this);
    }
}