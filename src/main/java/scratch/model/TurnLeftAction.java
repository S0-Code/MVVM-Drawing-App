package scratch.model;

public class TurnLeftAction extends AbstractActionTurn {

    public TurnLeftAction(Pen pen) {
        super(pen);
        setName("Tourner à gauche de ");
        setType(Type.TURN_LEFT);
    }

    public TurnLeftAction(TurnLeftAction TurnLeftActionOriginal) {
        this(TurnLeftActionOriginal.getPen());
        setValue(TurnLeftActionOriginal.valueProperty().get());
    }

    @Override
    public void execute() {
        getPen().turnLeft(this.valueProperty().get().resolve());
    }

    @Override
    public Action copy() {
        return new TurnLeftAction(this);
    }
}
