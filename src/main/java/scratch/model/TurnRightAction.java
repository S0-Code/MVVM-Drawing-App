package scratch.model;

public class TurnRightAction extends AbstractActionTurn{

    public TurnRightAction(Pen pen) {
        super(pen);
        setName("Tourner à droite de ");
        setType(Type.TURN_RIGHT);
    }

    public TurnRightAction(TurnRightAction TurnRightActionOriginal) {
        this(TurnRightActionOriginal.getPen());
        setValue(TurnRightActionOriginal.valueProperty().get());

    }

    @Override
    public void execute() {
        getPen().turnRight(this.valueProperty().get().resolve());
    }

    @Override
    public Action copy() {
        return new TurnRightAction(this);
    }
}
