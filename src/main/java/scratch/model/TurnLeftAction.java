package scratch.model;

public class TurnLeftAction extends AbstractActionTurn {

    public TurnLeftAction(Pen pen) {
        super(pen);
        setName("Tourner à gauche de ");
        setType(Type.TURN_LEFT);
    }

    public TurnLeftAction(TurnLeftAction TurnLeftActionOriginal) {
        super(TurnLeftActionOriginal.getPen());
        setName(TurnLeftActionOriginal.getName());
        setType(TurnLeftActionOriginal.getType());
    }

    @Override
    public Action copy() {
        TurnLeftAction clone = new TurnLeftAction(this.getPen());
        clone.setAngle(this.getAngle());
        clone.setValue(this.getAngle());
        return clone;
    }

    @Override
    public void execute() {
        getPen().turnLeft(getValue());
    }
}
