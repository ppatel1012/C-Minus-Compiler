package absyn;

public class Param extends Absyn {
    public TypeSpec type;
    public String name;
    public boolean isArray;  // true if parameter is array (ID[])
    
    public Param(TypeSpec type, String name) {
        this.type = type;
        this.name = name;
        this.isArray = false;
    }
    
    public Param(TypeSpec type, String name, boolean isArray) {
        this.type = type;
        this.name = name;
        this.isArray = isArray;
    }
    
    // public void accept(AbsynVisitor v, int level) {
    //     v.visit(this, level);
    // }
    public void accept(AbsynVisitor v) {  // ONE parameter
        v.visit(this);
    }
}