package scratch.model;

public class TurnLeftAction extends AbstractActionTurn {
    private String name = "Tourner à gauche de ";
    public TurnLeftAction(Pen pen) {
        super(pen);
        setName("Tourner à gauche de ");
    }

    @Override
    public void execute() {
        pen.turnLeft(getValue());
    }
}
