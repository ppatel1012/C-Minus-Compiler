package absyn;

public class StmtList extends Absyn {
    public Stmt head;
    public StmtList tail;
    
    public StmtList(Stmt head, StmtList tail) {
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