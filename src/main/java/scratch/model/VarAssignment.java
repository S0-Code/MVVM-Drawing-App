package scratch.model;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;

public class VarAssignment extends AbstractActionWithParameter {

    private Variable variable;

    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("Affectation invalide");


    public VarAssignment(Pen pen) {
        this(pen, new Variable("", 0));
    }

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

    public void setVariable(Variable variable) {
        this.variable = variable;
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
        VarAssignment copy = new VarAssignment(
                getPen(),
                new Variable(variable.getName(), variable.getStoredValue())
        );

        if (valueProperty().get() != null) {
            copy.setValue(valueProperty().get().copy());
        }

        return copy;
    }

    @Override
    public ReadOnlyStringProperty validate() {
        return validationMessage;
    }

    @Override
    public String displayWithValue() {
        String varName = variable != null ? variable.getName() : "";
        String val = valueProperty().get() != null ? valueProperty().get().asText() : "";

        return getName() + " " + varName + " = " + val;
    }
}