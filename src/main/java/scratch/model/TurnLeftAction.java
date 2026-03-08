package scratch.model;

public class TurnLeftAction extends AbstractActionTurn {

    public TurnLeftAction(Pen pen) {
        super(pen);
        setName("Tourner à gauche de ");
        setType(Type.TURN_LEFT);
    }

    public TurnLeftAction(TurnLeftAction TurnLeftActionOriginal) {
        this(TurnLeftActionOriginal.getPen());
        setValue(TurnLeftActionOriginal.getValue());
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

    @Override
    public Action copy() {
        return new TurnLeftAction(this);
    }
}
