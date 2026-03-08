package scratch.model;

public class TurnRightAction extends AbstractActionTurn{

    public TurnRightAction(Pen pen) {
        super(pen);
        setName("Tourner à droite de ");
    }

    @Override
    public Action copy() {
        TurnRightAction clone = new TurnRightAction(this.pen);
        clone.setAngle(this.getAngle());
        clone.setValue(this.getAngle());
        return clone;
    }

    @Override
    public void execute() {
        pen.turnRight(getValue());
    }
}
