package scratch.model;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyStringProperty;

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

}
