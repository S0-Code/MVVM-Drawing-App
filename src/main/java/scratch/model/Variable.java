package scratch.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Variable implements VariableOrLitteral{

    private StringProperty var_name = new SimpleStringProperty("");
    private IntegerProperty value = new SimpleIntegerProperty();

    public Variable(StringProperty var_name) {
        this.var_name = var_name;
    }
    @Override
    public boolean isValid(int min, int max) {
        // Une variable est valide si son nom existe
        return var_name != null && !var_name.get().trim().isEmpty();
    }
    @Override
    public void setValue(int value) {
        this.value.set(value);
    }

    @Override
    public void resolve() {

    }
}
