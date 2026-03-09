package scratch.model;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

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

    @Override
    public ReadOnlyIntegerProperty valueProperty() {
        return null;
    }
}
