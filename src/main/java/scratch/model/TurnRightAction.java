package scratch.model;

public class TurnRightAction extends AbstractActionTurn{

    public TurnRightAction(Pen pen) {
        super(pen);
        setName("Tourner à droite de ");
    }

    @Override
    public void execute() {
        pen.turnRight(getValue());
    }
}
