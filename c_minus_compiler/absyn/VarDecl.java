package absyn;

public class VarDecl extends Decl {
    public int size;  // 0 for scalar, >0 for array
    
    // Add row/col to all constructors
    public VarDecl(int row, int col, TypeSpec type, String name) {
        this.row = row;
        this.col = col;
        this.type = type;
        this.name = name;
        this.size = 0;  // scalar
    }
    
    public VarDecl(int row, int col, TypeSpec type, String name, String sizeStr) {
        this.row = row;
        this.col = col;
        this.type = type;
        this.name = name;
        this.size = Integer.parseInt(sizeStr);
    }
    
    public VarDecl(int row, int col, TypeSpec type, String name, int size) {
        this.row = row;
        this.col = col;
        this.type = type;
        this.name = name;
        this.size = size;
    }
    
    public void accept(AbsynVisitor v) {
        v.visit(this);
    }
}