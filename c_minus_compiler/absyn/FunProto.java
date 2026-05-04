package absyn;

public class FunProto extends Decl {
    public ParamList params;
    
    public FunProto(TypeSpec type, String name, ParamList params) {
        this.type = type;
        this.name = name;
        this.params = params;
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  // ONE parameter
        v.visit(this);
    }
}