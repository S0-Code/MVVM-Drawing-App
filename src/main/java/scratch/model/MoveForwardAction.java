package scratch.model;

public class MoveForwardAction extends AbstractActionWithParameter{


    MoveForwardAction(Pen pen){
        super(pen);
        setName("Avancer de ");
        setValue(30);
        setType(Type.MOVE_FORWARD);
    }

    MoveForwardAction(MoveForwardAction moveForwardActionOriginal) {
        this(moveForwardActionOriginal.getPen());
        setValue(moveForwardActionOriginal.getValue());
    }

    @Override
    public void execute() {
        getPen().moveForward(getValue());
    }

    @Override
    public Action copy() {
        return new MoveForwardAction(this);
    }


}
