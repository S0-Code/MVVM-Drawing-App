package scratch.model;

import javafx.beans.Observable;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.util.List;

public class Variable implements VariableOrLitteral {

    private StringProperty name = new SimpleStringProperty();
    private int value;

    public Variable(String name) {
        this(name, 0);
    }

    public Variable(String name, int value) {
        this.name.set(name);
        this.value = value;
    }


    public int getStoredValue() {
        return value;
    }

    public void setStoredValue(int value) {
        this.value = value;
    }

    @Override
    public int resolve() {
        return value;
    }

    @Override
    public boolean isValid(int min, int max) {
        return name != null && !name.get().trim().isEmpty();
    }

    @Override
    public String getName() {
        return name.get();
    }

    @Override
    public VariableOrLitteral copy() {
        return new Variable(getName(), getStoredValue());
    }

    @Override
    public void setName(String varName) {
        this.name.set(varName);
    }

    @Override
    public ReadOnlyStringProperty nameProperty() {
        return name;
    }

    @Override
    public List<String> getReferencedVariableNames() {
        String name = getName();
        return name == null || name.isBlank() ? List.of() : List.of(name);
    }
    @Override
    public Observable[] getObservables() {
        return new Observable[]{nameProperty()};
    }

    @Override
    public String toString() {
        return name.get();
    }

}