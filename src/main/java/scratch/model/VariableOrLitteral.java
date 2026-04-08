package scratch.model;

import javafx.beans.Observable;
import javafx.beans.property.ReadOnlyStringProperty;

import java.util.List;
import java.util.Map;

public interface VariableOrLitteral {
    String getName();
    boolean isValid(int min, int max);
    int resolve();
    VariableOrLitteral copy();

    void setName(String varName);
    Observable[] getObservables();


    ReadOnlyStringProperty nameProperty();
    List<String> getReferencedVariableNames();

    // Chaque type décidera de ce qu'il doit faire avec la mémoire
    VariableOrLitteral linkToMemory(Map<String, Variable> memory);
}
