package scratch.model;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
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
        setValue(new Literal(30));
        setType(Type.MOVE_FORWARD);
    }

    MoveForwardAction(MoveForwardAction moveForwardActionOriginal) {
        this(moveForwardActionOriginal.getPen());
        setValue(moveForwardActionOriginal.valueProperty().get());
    }

    @Override
    public BooleanBinding isValidValueProperty() {
        return Bindings.createBooleanBinding(() -> {
            VariableOrLitteral expr = valueProperty().get();
            if (expr == null) return false;


            return expr.isValid(MIN_VALUE, MAX_VALUE);

        }, valueProperty());
    }
    @Override
    public void execute() {
        getPen().moveForward(this.valueProperty().get().resolve());
    }

    @Override
    public Action copy() {
        return new MoveForwardAction(this);
    }

    @Override
    public ReadOnlyStringProperty validationMessageProperty(){
        return validationMessage;
    }

    @Override
    public String getRuntimeError(Sheet sheet) {
        VariableOrLitteral valueObj = valueProperty().get();
        if (valueObj != null) {
            int distance = valueObj.resolve();
            if (distance > MAX_VALUE) {
                return "Runtime Error";
            }
        }
        return null;
    }


}
