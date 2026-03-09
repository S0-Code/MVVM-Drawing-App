package scratch.model;

import javafx.beans.property.ReadOnlyIntegerProperty;

public interface Action {
     String displayName();
     String displayWithValue();
     void execute();
     Action copy();
     ReadOnlyIntegerProperty valueProperty();
    void setValue(int newVal);
}
