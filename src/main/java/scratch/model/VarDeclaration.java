package scratch.model;

import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;

import java.util.List;

public class VarDeclaration extends AbstractActionWithParameter {

    private Variable variable;
    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("Le nom de variable ne peut pas être vide");

    public VarDeclaration(Pen pen) {
        this(pen, new Variable("", 0));
    }

    public VarDeclaration(Pen pen, Variable variable) {
        super(pen);
        this.variable = variable;
        setName("Déclaration de variable ");
        setType(Type.VAR_DECLARATION);
        setValue(new Variable(""));
    }

    public Variable getVariable() {
        return variable;
    }

    public void setVariable(Variable variable) {
        this.variable = variable;
    }

    @Override
    public void execute() {
        if (valueProperty().get() != null) {
            variable.setStoredValue(valueProperty().get().resolve());
        }
    }

    @Override
    public Observable[] getObservables() {
        return new Observable[]{ valueProperty(), variable.nameProperty() };
    }

    @Override
    public BooleanBinding isValidValueProperty() {
        return Bindings.createBooleanBinding(
                () -> variable != null
                        && variable.getName() != null
                        && !variable.getName().trim().isEmpty()
                        && valueProperty().get() != null,
                valueProperty(),
                variable.nameProperty()
        );
    }

    @Override
    public Action copy() {
        VarDeclaration copy = new VarDeclaration(getPen(), new Variable(variable.getName(), variable.getStoredValue()));
        copy.setValue(valueProperty().get().copy());
        return copy;
    }

    @Override
    public ReadOnlyStringProperty validationMessageProperty() {
        return validationMessage;
    }

    @Override
    public String displayWithValue() {
        return getName()  + valueProperty().get().getName() ;
    }

    @Override
    public boolean isVariableDeclaration() {
        return true;
    }

    @Override
    public String getDeclaredVariableName() {
        VariableOrLitteral value = valueProperty().get();
        return value == null ? null : value.getName();
    }

    @Override
    public List<String> getUsedVariableNames() {
        return List.of();
    }

    @Override
    public List<String> getWrittenVariableNames() {
        return List.of();
    }
}