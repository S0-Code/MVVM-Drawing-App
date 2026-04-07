package scratch.model;

import javafx.beans.Observable;
import javafx.beans.property.*;

import java.util.List;
import java.util.Map;

public class Variable implements VariableOrLitteral {

    private StringProperty name = new SimpleStringProperty();
    private final IntegerProperty valueProperty = new SimpleIntegerProperty(0);

    public Variable(String name) {
        this(name, 0); // Initialisation à 0 respectée
    }

    public Variable(String name, int value) {
        this.name.set(name);
        this.valueProperty.set(value);
    }


    public int getStoredValue() {
        return valueProperty.get();
    }

    public void setStoredValue(int value) {
        this.valueProperty.set(value);
    }

    @Override
    public int resolve() {
        return valueProperty.get();
    }

    public IntegerProperty valueProperty() {
        return valueProperty;
    }

    @Override
    public VariableOrLitteral linkToMemory(Map<String, Variable> memory) {
        String varName = getName();
        if (varName != null && !varName.trim().isEmpty()) {
            memory.putIfAbsent(varName, new Variable(varName, 0));
            return memory.get(varName); // Renvoie l'instance officielle partagée !
        }
        return this;
    }

    @Override
    public boolean isValid(int min, int max) {
        String varName = name.get();
        if (varName == null || varName.trim().isEmpty()) {
            return false;
        }
        // RÈGLE MÉTIER :
        // ^[a-zA-Z_]      -> Doit commencer par une lettre ou un underscore
        // [a-zA-Z0-9_]*$  -> Suivi de 0 ou plusieurs lettres, chiffres ou underscores jusqu'à la fin
        return varName.matches("^[a-zA-Z_][a-zA-Z0-9_]*$");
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