package scratch.model;

public class TurnRightAction extends AbstractActionTurn{
    public TurnRightAction(Pen pen) {
        super(pen);
    }

    @Override
    public void execute() {
        pen.turnRight(getValue());
    }
}
