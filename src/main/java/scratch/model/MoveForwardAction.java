package scratch.model;

public class MoveForwardAction extends AbstractActionWithParameter{
    int distance = 30;

    MoveForwardAction(Pen pen){
        super(pen);

    }
    @Override
    public void setValue(int value) {

    }

    @Override
    public void execute() {
        pen.moveForward(distance);
    }
}
