package scratch.model;

public class TurnLeftAction extends AbstractActionTurn {
    public TurnLeftAction(Pen pen) {
        super(pen);
        setValue(90);
    }

    @Override
    public void execute() {
        pen.turnLeft(getValue());
    }
}
