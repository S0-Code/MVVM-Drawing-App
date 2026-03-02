package scratch.model;

public abstract class AbstractActionWithParameter extends AbstractAction{
    private int value;

    public AbstractActionWithParameter(Pen pen) {
        super(pen);
    }

    @Override
    public String displayName() { return getName(); }

    @Override
    public String displayWithValue() {
        return getName() + " " + getValue();
    }

    public void setValue(int value) {
        this.value = value;
    };

    public int getValue() {
        return value;
    }

    @Override
    public void execute() {
        super.execute();
    }

    @Override
    public String toString() {
        return super.toString() + value;
    }
}
