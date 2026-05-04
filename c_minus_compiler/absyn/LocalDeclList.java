package absyn;

public class LocalDeclList extends Absyn {
    public VarDecl head;
    public LocalDeclList tail;
    
    public LocalDeclList(VarDecl head, LocalDeclList tail) {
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