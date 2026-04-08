package scratch.model;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;


public class Repeat extends AbstractActionWithParameter {

    private int targetCount = 0;
    private int currentCount = 0;

    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("Le nombre de répétitions doit être > 0");

    public Repeat(Pen pen) {
        super(pen);
        setName("Répéter");
        setType(Type.REPEAT);
        setValue(new Literal(4));
    }

    @Override
    public boolean opensRepeatBlock() {
        return true;
    }

    @Override
    public void execute() {
        // Au moment où on passe sur "Répéter", on initialise le compteur !
        targetCount = valueProperty().get().resolve();
        currentCount = 0;
    }

    @Override
    public boolean shouldEnterLoop() {
        return targetCount > 0; // Si c'est 0 ou moins, on sautera la boucle
    }

    @Override
    public boolean shouldRepeat() {
        currentCount++; // Un tour de fait !
        return currentCount < targetCount; // Reste-t-il des tours ?
    }

    @Override
    public BooleanBinding isValidValueProperty() {
        return Bindings.createBooleanBinding(() -> {
            VariableOrLitteral val = valueProperty().get();
            return val != null && val.isValid(1, Integer.MAX_VALUE);
        }, valueProperty());
    }

    @Override
    public Action copy() {
        Repeat copy = new Repeat(getPen());
        if (valueProperty().get() != null) {
            copy.setValue(valueProperty().get().copy());
        }
        return copy;
    }

    @Override
    public ReadOnlyStringProperty validationMessageProperty() { return validationMessage; }
}