package scratch.model;

public abstract class AbstractActionWithoutParameter extends AbstractAction {
    public AbstractActionWithoutParameter(Pen pen) {
        super(pen);
    }

    @Override
    public String displayName() { return getName(); }

    @Override
    public String displayWithValue() { return getName(); }

    @Override
    public void execute() {

    }
}
