package absyn;

public class DeclList extends Absyn {
    public Decl head;
    public DeclList tail;
    
    public DeclList(Decl head, DeclList tail) {
        this.head = head;
        this.tail = tail;
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  // ONE parameter
        v.visit(this);
    }
}