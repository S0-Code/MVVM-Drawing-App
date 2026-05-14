package scratch.model;

import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class AbstractActionWithTwoParameters extends AbstractActionWithParameter {

    // La fameuse deuxième boîte pour stocker la hauteur, le Y, ou le nombre de côtés !
    private final ObjectProperty<VariableOrLitteral> secondaryValue = new SimpleObjectProperty<>();

    public AbstractActionWithTwoParameters(Pen pen) {
        super(pen);
    }

    @Override
    public ObjectProperty<VariableOrLitteral> secondaryValueProperty() {
        return secondaryValue;
    }

    @Override
    public void setSecondaryValue(VariableOrLitteral value) {
        this.secondaryValue.set(value);
    }

    // --- ON FORCE LES CLASSES FILLES À DÉFINIR LES LIMITES ---
    protected abstract int getMin1();
    protected abstract int getMax1();
    protected abstract int getMin2();
    protected abstract int getMax2();
    // --- LA VALIDATION EST ÉCRITE UNE SEULE FOIS ICI ---
    @Override
    public BooleanBinding isValidValueProperty() {
        return Bindings.createBooleanBinding(() -> {
            VariableOrLitteral val1 = valueProperty().get();
            VariableOrLitteral val2 = secondaryValueProperty().get();
            if (val1 == null || val2 == null) {
                return false;
            }
            // On utilise les getters abstraits pour valider !
            return val1.isValid(getMin1(), getMax1()) && val2.isValid(getMin2(), getMax2());
        }, valueProperty(), secondaryValueProperty());
    }



    @Override
    public Observable[] getObservables() {
        return new Observable[]{ valueProperty(), secondaryValueProperty() };
    }

    // Le moteur de validation doit savoir si la 2ème valeur est une variable
    @Override
    public List<String> getUsedVariableNames() {
        // 1. On récupère la liste de la première valeur (gérée par le parent)
        List<String> used = new ArrayList<>(super.getUsedVariableNames());

        // 2. On ajoute la deuxième valeur si c'est une variable
        VariableOrLitteral v2 = secondaryValueProperty().get();
        if (v2 instanceof Variable) {
            used.add(v2.getName());
        }
        return used;
    }

    // Branchement à la mémoire pour l'exécution
    @Override
    public void linkToMemory(Map<String, Variable> memory) {
        // 1. Le parent s'occupe de lier la première valeur
        super.linkToMemory(memory);

        // 2. On s'occupe de lier la deuxième
        VariableOrLitteral val2 = secondaryValueProperty().get();
        if (val2 != null) {
            secondaryValueProperty().set(val2.linkToMemory(memory));
        }
    }
}