package scratch.model;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;

public abstract  class AbstractActionTurn extends AbstractActionWithParameter{
    private final int MIN_VALUE  = 1;
    private final int MAX_VALUE = 180;
    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("La valeur doit être comprise entre " + MIN_VALUE + " et " + MAX_VALUE);
    public AbstractActionTurn(Pen pen) {
        super(pen);
        setValue(new Literal(90));
    }

    public int get_MIN_VALUE() {
        return MIN_VALUE;
    }

    public int get_MAX_VALUE() {
        return MAX_VALUE;
    }

    @Override
    public BooleanBinding isValidValueProperty() {
        return Bindings.createBooleanBinding(() -> {
            VariableOrLitteral expr = valueProperty().get();
            return expr != null && expr.isValid(MIN_VALUE, MAX_VALUE);
        }, valueProperty());
    }
    @Override
    public ReadOnlyStringProperty validationMessageProperty(){
        return validationMessage;
    }



}
