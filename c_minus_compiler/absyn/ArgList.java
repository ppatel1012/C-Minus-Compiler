package absyn;

public class ArgList extends Absyn {
    public Exp head;
    public ArgList tail;
    
    public ArgList(Exp head, ArgList tail) {
        this.head = head;
        this.tail = tail;
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  //ONE parameter
        v.visit(this);
    }
}