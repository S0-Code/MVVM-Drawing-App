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
import java.util.Map;

public class VarAssignment extends AbstractActionWithParameter {

    private final ObjectProperty<Variable> targetVariable = new SimpleObjectProperty<>();

    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("Affectation invalide");

    public VarAssignment(Pen pen) {
        this(pen, new Variable(""));
    }

    public VarAssignment(Pen pen, Variable targetVariable) {
        super(pen);
        this.targetVariable.set(targetVariable);

        setName("Assignation de la variable");
        setType(Type.VAR_ASSIGNMENT);

        // La valeur assignée peut être un littéral (ex: 0) ou une autre variable
        setValue(new Literal(0));
    }

    public Variable getTargetVariable() {
        return targetVariable.get();
    }

    public void setTargetVariable(Variable targetVariable) {
        this.targetVariable.set(targetVariable);
    }

    @Override
    public String getTargetVariableName() {
        return targetVariable.get() != null ? targetVariable.get().getName() : null;
    }

    @Override
    public void execute() {
        // On modifie la valeur de la variable CIBLE (qui existe déjà)
        // avec la valeur résolue du paramètre (Literal ou autre Variable)
        if (valueProperty().get() != null && targetVariable.get() != null) {
            int valueToAssign = valueProperty().get().resolve();
            targetVariable.get().setStoredValue(valueToAssign);
        }
    }

    @Override
    public void linkToMemory(Map<String, Variable> memory) {
        // 1. Gère la "Valeur" (via AbstractActionWithParameter)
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
    public BooleanBinding isValidValueProperty() {
        return Bindings.createBooleanBinding(() -> {
            Variable target = targetVariable.get();
            VariableOrLitteral val = valueProperty().get();

            // On vérifie que la cible a un nom valide ET que la valeur est valide
            // (Aucune limitation mathématique pour l'assignation selon les consignes)
            return target != null && target.isValid(0, 0) &&
                    val != null && val.isValid(Integer.MIN_VALUE, Integer.MAX_VALUE);
        }, targetVariable, valueProperty());
    }

    @Override
    public Action copy() {
        Variable currentTarget = targetVariable.get();
        VarAssignment copy = new VarAssignment(
                getPen(),
                new Variable(currentTarget != null ? currentTarget.getName() : "",
                        currentTarget != null ? currentTarget.getStoredValue() : 0)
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
    public String displayWithValue() {
        String varName = (targetVariable.get() != null) ? targetVariable.get().getName() : "?";
        String val = (valueProperty().get() != null) ? valueProperty().get().getName() : "?";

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

    @Override
    public void setTargetVariableName(String name) {
        if (targetVariable.get() != null) targetVariable.get().setName(name);
    }

}