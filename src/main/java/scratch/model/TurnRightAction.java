package scratch.model;

public class TurnRightAction extends AbstractActionTurn{

    public TurnRightAction(Pen pen) {
        super(pen);
        setName("Tourner à droite de ");
        setType(Type.TURN_RIGHT);
    }

    public TurnRightAction(TurnRightAction TurnRightActionOriginal) {
        this(TurnRightActionOriginal.getPen());
        setValue(TurnRightActionOriginal.getValue());
    }

    @Override
    public Action copy() {
        TurnRightAction clone = new TurnRightAction(this.getPen());
        clone.setAngle(this.getAngle());
        clone.setValue(this.getAngle());
        return clone;
    }

    @Override
    public void execute() {
        getPen().turnRight(getValue());
    }

    @Override
    public Action copy() {
        return new TurnRightAction(this);
    }
}
