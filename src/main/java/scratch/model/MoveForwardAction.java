package scratch.model;

public class MoveForwardAction extends AbstractActionWithParameter{


    MoveForwardAction(Pen pen){
        super(pen);
        setName("Avancer de ");
        setValue(30);
    }

    @Override
    public void execute() {
        pen.moveForward(getValue());
    }


}
