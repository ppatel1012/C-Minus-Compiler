package absyn;

public class FunDecl extends Decl {
    public ParamList params;
    public CompoundStmt body;
    
    public FunDecl(int row, int col, TypeSpec type, String name, ParamList params, CompoundStmt body) {
        this.row = row;
        this.col = col;
        this.type = type;
        this.name = name;
        this.params = params;
        this.body = body;
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  // ONE parameter
        v.visit(this);
    }
}