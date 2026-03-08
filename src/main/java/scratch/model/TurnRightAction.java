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
    public void execute() {
        getPen().turnRight(getValue());
    }

    @Override
    public Action copy() {
        return new TurnRightAction(this);
    }
}
