package scratch.model;

import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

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

    public String getName() {
        return name.get();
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
    public String asText() {
        return name.get();
    }

    @Override
    public VariableOrLitteral copy() {
        return this;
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
    public String toString() {
        return name.get();
    }
}