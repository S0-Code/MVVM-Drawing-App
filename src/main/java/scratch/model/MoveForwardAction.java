package scratch.model;

public class MoveForwardAction extends AbstractActionWithParameter{
    private int distance = 30;


    MoveForwardAction(Pen pen){
        super(pen);
        setName("Avancer de ");
    }
    @Override
    public void setValue(int value) {
        this.distance = value;
    }

    @Override
    public void execute() {
        pen.moveForward(distance);
    }


}
