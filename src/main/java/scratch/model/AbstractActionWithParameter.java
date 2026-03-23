package scratch.model;

import javafx.beans.property.*;

public abstract class AbstractActionWithParameter extends AbstractAction{
    private final ObjectProperty<VariableOrLitteral> value = new SimpleObjectProperty<>();

    public AbstractActionWithParameter(Pen pen) {
        super(pen);
    }

    @Override
    public String displayName() { return getName(); }

    @Override
    public String displayWithValue() {
        return getName() + " " + this.valueProperty().get();
    }

    @Override
    public void setValue(VariableOrLitteral value) {
        this.value.set(value);
    }
    @Override
    public ObjectProperty<VariableOrLitteral> valueProperty() {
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
