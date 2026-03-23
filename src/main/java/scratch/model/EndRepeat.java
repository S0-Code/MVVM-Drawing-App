package scratch.model;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyStringProperty;

public class EndRepeat extends AbstractAction{


    public EndRepeat(Pen pen) {
        super(pen);
    }

    @Override
    public void execute() {
        super.execute();
    }

    @Override
    public BooleanBinding isValidValueProperty() {
        return null;
    }

    @Override
    public String displayName() {
        return "";
    }

    @Override
    public String displayWithValue() {
        return "";
    }

    @Override
    public Action copy() {
        return null;
    }

    @Override
    public ReadOnlyIntegerProperty valueProperty() {
        return null;
    }

    @Override
    public void setValue(int newVal) {

    }

    @Override
    public ReadOnlyStringProperty validate() {
        return null;
    }
}
