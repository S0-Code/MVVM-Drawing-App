package scratch.model;

public abstract class AbstractAction implements Action{
    private String name;
    private Pen pen;
    private Type type;

    public AbstractAction(Pen pen) {
        this.pen = pen;
    }


    public void setName(String name) {
        this.name = name;
    }

    public Pen getPen() {
        return pen;
    }


    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    @Override
    public void execute() {

    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
