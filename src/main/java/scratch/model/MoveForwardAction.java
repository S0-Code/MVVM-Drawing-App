package scratch.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class MoveForwardAction extends AbstractActionWithParameter{

    private final IntegerProperty distance = new SimpleIntegerProperty(30);


    MoveForwardAction(Pen pen){
        super(pen);
        setName("Avancer de ");
        setValue(distance.get());
        setType(Type.MOVE_FORWARD);
    }
    MoveForwardAction(MoveForwardAction moveForwardActionOriginal) {
        super(moveForwardActionOriginal.getPen());
        setName(moveForwardActionOriginal.getName());
        setValue(moveForwardActionOriginal.getValue());
        setType(moveForwardActionOriginal.getType());
    }

    @Override
    public Action copy() {
        MoveForwardAction copy = new MoveForwardAction(this.getPen());
        copy.setDistance(this.getDistance());
        copy.setValue(this.getValue());
        return copy;
    }


    public IntegerProperty distanceProperty() {
        return distance;
    }

    public int getDistance() {
        return distance.get();
    }

    public void setDistance(int value) {
        if (value >= 1 && value <= 100) { // Règle métier : 1 à 100 pixels
            this.distance.set(value);
            setValue(value);
        }
    }
    @Override
    public void execute() {
        getPen().moveForward(getValue());
    }


}
