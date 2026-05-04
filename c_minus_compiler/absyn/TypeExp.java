package absyn;

public class TypeExp {
    public static final int INT = 0;
    public static final int VOID = 1;

    public int type;

    public TypeExp(int type) {
        this.type = type;
    }
}