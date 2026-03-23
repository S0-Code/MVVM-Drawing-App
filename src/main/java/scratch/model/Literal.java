package scratch.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class Literal implements VariableOrLitteral {

    private final IntegerProperty value = new SimpleIntegerProperty();

    public Literal(int value) {
        this.value.set(value);
    }


    @Override
    public void setValue(int value) {
        this.value.set(value);
    }


    @Override
    public boolean isValid(int min, int max) {
        return this.value.get() >= min && this.value.get() <= max;
    }

    @Override
    public void resolve() {

    }
}
