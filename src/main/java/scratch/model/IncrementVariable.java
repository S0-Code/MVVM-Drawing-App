package scratch.model;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;

public class IncrementVariable extends AbstractAction {

    private final Variable variable;
    private final BooleanBinding validValue;
    private final ObjectProperty<VariableOrLitteral> value = new SimpleObjectProperty<>();

    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("La variable et la valeur doivent être valides");

    public IncrementVariable(Pen pen, Variable variable) {
        super(pen);
        this.variable = variable;

        setName("Inc/Dec variable");
        setType(Type.INCREMENT_VARIABLE);

        value.set(new Literal(1));

        validValue = Bindings.createBooleanBinding(() -> {
            VariableOrLitteral v = value.get();
            return variable != null
                    && variable.getName() != null
                    && !variable.getName().trim().isEmpty()
                    && v != null
                    && v.isValid(Integer.MIN_VALUE, Integer.MAX_VALUE);
        }, value);
    }

    public Variable getVariable() {
        return variable;
    }

    @Override
    public void execute() {
        if (variable != null && value.get() != null) {
            int currentValue = variable.resolve();
            int deltaValue = value.get().resolve();
            variable.setStoredValue(currentValue + deltaValue);
        }
    }

    @Override
    public BooleanBinding isValidValueProperty() {
        return validValue;
    }

    @Override
    public String displayName() {
        return getName();
    }

    @Override
    public String displayWithValue() {
        String varName = variable != null ? variable.getName() : "";
        String val = value.get() != null ? value.get().asText() : "";
        return varName + " += " + val;
    }

    @Override
    public Action copy() {
        IncrementVariable copy = new IncrementVariable(getPen(), variable);

        VariableOrLitteral val = valueProperty().get();
        if (val instanceof Literal literal) {
            copy.setValue(new Literal(literal.resolve()));
        } else if (val instanceof Variable var) {
            copy.setValue(var);
        }

        return copy;
    }

    @Override
    public ObjectProperty<VariableOrLitteral> valueProperty() {
        return value;
    }

    @Override
    public void setValue(VariableOrLitteral newVal) {
        value.set(newVal);
    }

    @Override
    public ReadOnlyStringProperty validate() {
        return validationMessage;
    }
}