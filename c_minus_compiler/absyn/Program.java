package absyn;

public class Program extends Absyn {
    public DeclList declList;
    
    public Program(DeclList declList) {
        this.declList = declList;
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  // ONE parameter
        v.visit(this);
    }
}