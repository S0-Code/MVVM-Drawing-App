package scratch.model;

import javafx.beans.Observable;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.StringProperty;

public interface VariableOrLitteral {
    String asText();
    boolean isValid(int min, int max);
    int resolve();
    VariableOrLitteral copy();

    void setName(String varName);

    ReadOnlyStringProperty nameProperty();
}
