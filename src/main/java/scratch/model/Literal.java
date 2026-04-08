package scratch.model;

import javafx.beans.Observable;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleIntegerProperty;

import java.util.List;
import java.util.Map;

public class Literal implements VariableOrLitteral {

    private final IntegerProperty value = new SimpleIntegerProperty();

    public Literal(int value) {
        this.value.set(value);
    }



    public void setValue(int value) {
        this.value.set(value);
    }


    public IntegerProperty getValue() {
        return value;
    }

    @Override
    public VariableOrLitteral linkToMemory(Map<String, Variable> memory) {
        return this;
    }
    @Override
    public boolean isValid(int min, int max) {
        return this.value.get() >= min && this.value.get() <= max;
    }

    @Override
    public int resolve() {
        return value.get();
    }
    @Override
    public String getName() {
        return String.valueOf(value.get());
    }

    @Override
    public VariableOrLitteral copy() {
        return new Literal(resolve());
    }

    @Override
    public void setName(String varName) {
        // ne fais rien
    }

    @Override
    public ReadOnlyStringProperty nameProperty() {
        return null;
    }

    @Override
    public List<String> getReferencedVariableNames() {
        return List.of();
    }

    @Override
    public Observable[] getObservables() {
        return new Observable[]{};
    }

    @Override
    public String toString() {
        return getName();
    }

}
