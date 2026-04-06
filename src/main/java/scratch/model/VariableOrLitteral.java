package scratch.model;

import javafx.beans.Observable;
import javafx.beans.property.ReadOnlyStringProperty;

import java.util.List;

public interface VariableOrLitteral {
    String getName();
    boolean isValid(int min, int max);
    int resolve();
    VariableOrLitteral copy();

    void setName(String varName);
    Observable[] getObservables();


    ReadOnlyStringProperty nameProperty();
    List<String> getReferencedVariableNames();
}
