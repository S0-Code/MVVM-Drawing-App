package scratch.model;

import javafx.beans.Observable;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.StringProperty;

public interface Action {
    BooleanBinding isValidValueProperty();

    String displayName();

    String displayWithValue();

    void execute();

    Action copy();

    ObjectProperty<VariableOrLitteral> valueProperty();

    void setValue(VariableOrLitteral value);

    ReadOnlyStringProperty validate();

    Type getType();

    default Observable[] getObservables() {
        return new Observable[]{};
    }
}
