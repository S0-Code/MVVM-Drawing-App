package scratch.model;

import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;

import java.util.*;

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

        setName("Inc/Dec variable : ");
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
                this.targetVariable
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
    public void linkToMemory(Map<String, Variable> memory) {
        // 1. Gère la "Valeur" (via AbstractActionWithParameter) sans aucun instanceof
        super.linkToMemory(memory);

        // 2. Gère la "Cible" (targetVariable)
        Variable target = targetVariable.get();
        if (target != null) {
            String name = target.getName();
            if (name != null && !name.trim().isEmpty()) {
                memory.putIfAbsent(name, new Variable(name, 0));
                // On remplace la cible locale par celle de la mémoire
                targetVariable.set(memory.get(name));
            }
        }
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


    @Override
    public BooleanBinding isValidValueProperty() {
        return validValue;
    }

    @Override
    public String displayWithValue() {
        // On récupère bien la Variable via .get() d'abord !
        String varName = (targetVariable.get() != null && targetVariable.get().getName() != null)
                ? targetVariable.get().getName() : "";

        String val = (valueProperty().get() != null) ? valueProperty().get().getName() : "";

        return getName() + varName + " de " + val;
    }

    @Override
    public Action copy() {
        // utile pour le catalogue et le chargement
        String varName = (targetVariable.get() != null && targetVariable.get().getName() != null)
                ? targetVariable.get().getName() : "";

        int storedVal = targetVariable.get() != null ? targetVariable.get().getStoredValue() : 0;

        IncrementVariable copy = new IncrementVariable(
                getPen(),
                new Variable(varName, storedVal)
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

    @Override
    public void setTargetVariableName(String name) {
        if (targetVariable.get() != null) targetVariable.get().setName(name);
    }

}