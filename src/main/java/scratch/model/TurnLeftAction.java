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
    public void execute() {
        getPen().turnLeft(getValue());
    }
}
