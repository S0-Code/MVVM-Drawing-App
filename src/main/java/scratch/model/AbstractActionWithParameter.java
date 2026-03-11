package scratch.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public abstract class AbstractActionWithParameter extends AbstractAction{
    private final IntegerProperty value = new SimpleIntegerProperty();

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
    public void setValue(int value) {
        this.value.set(value);
    };
    @Override
    public ReadOnlyIntegerProperty valueProperty() {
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
