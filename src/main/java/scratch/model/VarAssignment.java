package scratch.model;

import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class VarAssignment extends AbstractActionWithParameter {

    private final ObjectProperty<Variable> targetVariable = new SimpleObjectProperty<>();

    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("Affectation invalide");


    public VarAssignment(Pen pen) {
        this(pen, new Variable("", 0));
    }

    public VarAssignment(Pen pen, Variable targetVariable) {
        super(pen);
        this.targetVariable.set(targetVariable);

        setName("Assign variable");
        setType(Type.VAR_ASSIGNMENT);

        setValue(new Literal(0));
    }

    public Variable getTargetVariable() {
        return targetVariable.get();
    }
    public ObjectProperty<Variable> targetVariableProperty() {
        return targetVariable;
    }

    public void setTargetVariable(Variable targetVariable) {
        this.targetVariable.set(targetVariable) ;
    }

    @Override
    public String getTargetVariableName() {
        return getTargetVariable().getName();
    }

    @Override
    public void execute() {
        if (valueProperty().get() != null) {
            targetVariable.get().setStoredValue(valueProperty().get().resolve());
        }
    }

    @Override
    public BooleanBinding isValidValueProperty() {
        return Bindings.createBooleanBinding(() ->
                                targetVariable.get().getName() != null &&
                                !targetVariable.get().getName().trim().isEmpty() &&
                                valueProperty().get() != null,
                valueProperty()
        );
    }

    @Override
    public Action copy() {
        VarAssignment copy = new VarAssignment(
                getPen(),
                new Variable(targetVariable.getName(), targetVariable.get().getStoredValue()));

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
    public String displayWithValue() {
        String varName = targetVariable.get().getName();
        String val = valueProperty().get() != null ? valueProperty().get().getName() : "";

        return getName() + " " + varName + " = " + val;
    }

    @Override
    public List<String> getUsedVariableNames() {
        List<String> names = new ArrayList<>();

        if (getTargetVariable() != null && getTargetVariable().getName() != null) {
            names.add(getTargetVariable().getName());
        }

        VariableOrLitteral value = valueProperty().get();
        if (value != null) {
            names.addAll(value.getReferencedVariableNames());
        }

        return names;
    }

    @Override
    public List<String> getWrittenVariableNames() {
        String name = getTargetVariableName();
        return name == null || name.isBlank() ? List.of() : List.of(name);
    }

    @Override
    public Observable[] getObservables() {
        List<Observable> observables = new ArrayList<>();

        observables.add(valueProperty());
        observables.add(targetVariable);

        if (targetVariable.get() != null) {
            observables.add(targetVariable.get().nameProperty());
        }

        if (valueProperty().get() != null) {
            Collections.addAll(observables, valueProperty().get().getObservables());
        }

        return observables.toArray(new Observable[0]);
    }
}