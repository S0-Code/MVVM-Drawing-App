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
