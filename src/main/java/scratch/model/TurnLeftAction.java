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

    @Override
    public String getRuntimeError(Sheet sheet) {
        VariableOrLitteral valueObj = valueProperty().get();
        if (valueObj != null) {
            int angle = valueObj.resolve();
            if (angle < get_MIN_VALUE()|| angle > get_MAX_VALUE()) {
                return "Runtime Error";
            }
        }
        return null;
    }
}
