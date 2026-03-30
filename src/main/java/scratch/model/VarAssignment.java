package scratch.model;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;

public class VarAssignment extends AbstractActionWithParameter {

    private final Variable variable;
    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("Affectation invalide");

    public VarAssignment(Pen pen, Variable variable) {
        super(pen);
        this.variable = variable;
        setName("Assign variable");
        setType(Type.VAR_ASSIGNMENT);
        setValue(new Literal(0));
    }

    public Variable getVariable() {
        return variable;
    }

    @Override
    public void execute() {
        if (variable != null && valueProperty().get() != null) {
            variable.setStoredValue(valueProperty().get().resolve());
        }
    }

    @Override
    public BooleanBinding isValidValueProperty() {
        return Bindings.createBooleanBinding(() ->
                        variable != null &&
                                variable.getName() != null &&
                                !variable.getName().trim().isEmpty() &&
                                valueProperty().get() != null,
                valueProperty()
        );
    }

    @Override
    public Action copy() {
        VarAssignment copy = new VarAssignment(getPen(), variable);
        copy.setValue(valueProperty().get());
        return copy;
    }

    @Override
    public ReadOnlyStringProperty validate() {
        return validationMessage;
    }

    @Override
    public String displayWithValue() {
        return getName() + " " + variable.getName() + " = " +
                (valueProperty().get() != null ? valueProperty().get().asText() : "");
    }
}