package scratch.model;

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
        setValue(90);
    }

    @Override
    public BooleanBinding isValidValueProperty(){
        return valueProperty().greaterThanOrEqualTo(MIN_VALUE).and(valueProperty().lessThanOrEqualTo(MAX_VALUE));
    }
    @Override
    public ReadOnlyStringProperty validate(){
        return validationMessage;
    }

}
