package scratch.model;

import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class IncrementVariable extends AbstractActionWithParameter {

    private final ObjectProperty<Variable> targetVariable = new SimpleObjectProperty<>();
    private final BooleanBinding validValue;


    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("La variable et la valeur doivent être valides");

    public IncrementVariable(Pen pen) {
        this(pen, new Variable("", 0));
    }

    public IncrementVariable(Pen pen, Variable targetVariable) {
        super(pen);
        this.targetVariable.set(targetVariable);

        setName("Inc/Dec variable");
        setType(Type.INCREMENT_VARIABLE);

        valueProperty().set(new Literal(0));
        validValue = Bindings.createBooleanBinding(
                () -> {
                    Variable target = this.targetVariable.get();
                    VariableOrLitteral v = valueProperty().get();

                    return target != null
                            && target.getName() != null
                            && !target.getName().trim().isEmpty()
                            && v != null
                            && v.isValid(Integer.MIN_VALUE, Integer.MAX_VALUE);
                },
                valueProperty(),
                this.targetVariable,
                this.targetVariable.get().nameProperty(),
                valueProperty().get().nameProperty()
        );
    }

    public Variable getTargetVariable() {
        return targetVariable.get();
    }

    public void setVariable(Variable variable) {
        targetVariable.set(variable);
    }

    @Override
    public void execute() {
        VariableOrLitteral val = valueProperty().get();

        if (val != null) {
            int currentValue = targetVariable.get().resolve();
            int deltaValue = val.resolve();
            targetVariable.get().setStoredValue(currentValue + deltaValue);
        }
    }
    @Override
    public Observable[] getObservables() {
        if (valueProperty().get() instanceof Variable var) {
            return new Observable[]{ valueProperty(), targetVariable.get().nameProperty(), var.nameProperty() };
        }
        return new Observable[]{ valueProperty(), targetVariable.get().nameProperty() };
    }
    @Override
    public BooleanBinding isValidValueProperty() {
        return validValue;
    }

    @Override
    public String displayWithValue() {
        String varName = targetVariable.getName();
        String val = valueProperty().get().getName();
        return getName() + " " + varName + " += " + val;
    }

    @Override
    public Action copy() {
        IncrementVariable copy = new IncrementVariable(
                getPen(),
                new Variable(targetVariable.getName(), targetVariable.get().getStoredValue())
        );

        if (valueProperty().get() != null) {
            copy.setValue(valueProperty().get().copy());
        }

        return copy;
    }


    @Override
    public ReadOnlyStringProperty validationMessageProperty() {
        return validationMessage;
    }

    @Override
    public String getTargetVariableName() {
        return getTargetVariable().getName();
    }

    @Override
    public List<String> getWrittenVariableNames() {
        List<String> result = new ArrayList<>();

        if (targetVariable.get() != null && !targetVariable.get().getName().isBlank()) {
            result.add(targetVariable.get().getName());
        }

        return result;
    }
}