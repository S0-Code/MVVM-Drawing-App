package scratch.model;

public abstract class AbstractActionWithParameter extends AbstractAction{
    int value;

    public AbstractActionWithParameter(Pen pen) {
        super(pen);
    }

    void setValue(int value){

    }

    @Override
    public void execute() {
        super.execute();
    }
}
