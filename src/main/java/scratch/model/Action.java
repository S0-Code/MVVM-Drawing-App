package scratch.model;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyStringProperty;

public interface Action {
    BooleanBinding isValidValueProperty();
     String displayName();
     String displayWithValue();
     void execute();
     Action copy();
     ReadOnlyIntegerProperty valueProperty();
    void setValue(int newVal);
    ReadOnlyStringProperty validate();
    Type getType();

}
