package scratch.model;

public class MoveForwardAction extends AbstractActionWithParameter{


    MoveForwardAction(Pen pen){
        super(pen);
        setName("Avancer de ");
        setValue(30);
        setType(Type.MOVE_FORWARD);
    }
    MoveForwardAction(MoveForwardAction moveForwardActionOriginal) {
        super(moveForwardActionOriginal.getPen());
        setName(moveForwardActionOriginal.getName());
        setValue(moveForwardActionOriginal.getValue());
        setType(moveForwardActionOriginal.getType());

    }

    @Override
    public void execute() {
        getPen().moveForward(getValue());
    }


}
