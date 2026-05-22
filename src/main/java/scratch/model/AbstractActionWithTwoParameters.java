package scratch.model;

import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class AbstractActionWithTwoParameters extends AbstractActionWithParameter {

    private final ObjectProperty<VariableOrLitteral> secondaryValue = new SimpleObjectProperty<>();

    // --- VARIABLES PRIVÉES IMPOSÉES ---
    private final String name1;
    private final int min1;
    private final int max1;

    private final String name2;
    private final int min2;
    private final int max2;

    private final ReadOnlyStringWrapper validationMessage;

    // Le constructeur demande maintenant le NOM des paramètres
    public AbstractActionWithTwoParameters(Pen pen, String name1, int min1, int max1, String name2, int min2, int max2) {
        super(pen);
        this.name1 = name1;
        this.min1 = min1;
        this.max1 = max1;

        this.name2 = name2;
        this.min2 = min2;
        this.max2 = max2;

        // Le message d'erreur de la zone de détails est hyper précis :
        this.validationMessage = new ReadOnlyStringWrapper(
                name1 + " [" + min1 + "-" + max1 + "] et " + name2 + " [" + min2 + "-" + max2 + "]"
        );
    }

    @Override
    public String displayWithValue() {
        return getName() + ": " + valueProperty().get() + ", " + secondaryValueProperty().get();
    }

    @Override
    public ObjectProperty<VariableOrLitteral> secondaryValueProperty() {
        return secondaryValue;
    }

    @Override
    public void setSecondaryValue(VariableOrLitteral value) {
        this.secondaryValue.set(value);
    }

    // --- LA VALIDATION EST ÉCRITE UNE SEULE FOIS ICI ---
    @Override
    public BooleanBinding isValidValueProperty() {
        return Bindings.createBooleanBinding(() -> {
            VariableOrLitteral val1 = valueProperty().get();
            VariableOrLitteral val2 = secondaryValueProperty().get();
            if (val1 == null || val2 == null) {
                return false;
            }
            return val1.isValid(min1, max1) && val2.isValid(min2, max2);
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

    @Override
    public ReadOnlyStringProperty validationMessageProperty() {
        return validationMessage;
    }

    @Override
    public String getRuntimeError(Sheet sheet) {
        VariableOrLitteral valueObj = valueProperty().get();
        VariableOrLitteral secondValueObj = secondaryValueProperty().get();
        if (valueObj != null && secondValueObj != null) {
            int val1 = valueObj.resolve();
            int val2 = secondValueObj.resolve();

            // On vérifie le premier paramètre
            if (val1 > max1 || val1 < min1) {
                return "Erreur exécution : " + name1 + " (" + val1 + ") est hors limites.";
            }
            // On vérifie le deuxième paramètre
            if (val2 > max2 || val2 < min2) {
                return "Erreur exécution : " + name2 + " (" + val2 + ") est hors limites.";
            }
        }
        return null;
    }
}