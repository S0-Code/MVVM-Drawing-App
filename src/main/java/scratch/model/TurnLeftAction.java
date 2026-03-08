package scratch.model;

public class TurnLeftAction extends AbstractActionTurn {
    private String name = "Tourner à gauche de ";
    public TurnLeftAction(Pen pen) {
        super(pen);
        setName("Tourner à gauche de ");
    }

    @Override
    public Action copy() {
        TurnLeftAction clone = new TurnLeftAction(this.pen);
        clone.setAngle(this.getAngle());
        clone.setValue(this.getAngle());
        return clone;
    }

    @Override
    public void execute() {
        pen.turnLeft(getValue());
    }
}
