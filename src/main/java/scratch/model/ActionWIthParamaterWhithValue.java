package scratch.model;

public abstract class ActionWIthParamaterWhithValue extends AbstractActionWithParameter{

    public ActionWIthParamaterWhithValue(Pen pen) {
        super(pen);
    }
    @Override
    public String toString() {
        return super.toString() + getValue();
    }
}
