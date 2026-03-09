package scratch.model;

import javafx.beans.property.ReadOnlyIntegerProperty;

public class MoveForwardAction extends AbstractActionWithParameter{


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
    public void execute() {
        getPen().moveForward(this.valueProperty().get());
    }

    @Override
    public Action copy() {
        return new MoveForwardAction(this);
    }

//    @Override
//    public ReadOnlyIntegerProperty valueProperty() {
//        return super.valueProperty();
//    }


}
