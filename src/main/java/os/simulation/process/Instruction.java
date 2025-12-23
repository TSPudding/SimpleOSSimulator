package os.simulation.process;

public class Instruction {

    public enum Type {
        CALC, IO, READ, WRITE
    }

    private final Type type;
    private final int pageNumber;

    public Instruction(Type type, int pageNumber) {
        this.type = type;
        this.pageNumber = pageNumber;
    }

    public Instruction(Type type) {
        this(type, -1);
    }

    public Type getType() {
        return type;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    @Override
    public String toString() {
        if (type == Type.READ || type == Type.WRITE) {
            return type + "(页 " + pageNumber + ")";
        }
        return type.toString();
    }
}
