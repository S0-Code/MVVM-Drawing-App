package scratch.model;

public abstract class AbstractAction implements Action{
    private String name;
    Pen pen;
    Type type;

    public AbstractAction(Pen pen) {
        this.pen = pen;
    }

    public void setName(String name) {
        this.name = name;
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
