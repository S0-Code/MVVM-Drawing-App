package scratch.model;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;

public class MoveForwardAction extends AbstractActionWithParameter{
    private final int MIN_VALUE = 1;
    private final int MAX_VALUE = 100;
    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("La valeur doit être comprise entre " + MIN_VALUE + " et " + MAX_VALUE);
    MoveForwardAction(Pen pen){
        super(pen);
        setName("Avancer de ");
        setValue(30);
        setType(Type.MOVE_FORWARD);
    }

    MoveForwardAction(MoveForwardAction moveForwardActionOriginal) {
        this(moveForwardActionOriginal.getPen());
        setValue(moveForwardActionOriginal.valueProperty().get());
    }

    @Override
    public BooleanBinding isValidValueProperty(){
        return valueProperty().greaterThanOrEqualTo(MIN_VALUE).and(valueProperty().lessThanOrEqualTo(MAX_VALUE));
    }

    @Override
    public void execute() {
        getPen().moveForward(this.valueProperty().get());
    }

    @Override
    public Action copy() {
        return new MoveForwardAction(this);
    }

    @Override
    public ReadOnlyStringProperty validate(){
        return validationMessage;
    }


}
