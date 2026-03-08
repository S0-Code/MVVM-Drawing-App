package scratch.model;

public class PenUpAction extends AbstractActionWithoutParameter{

    public PenUpAction(Pen pen) {
        super(pen);
        setName("Lever stylo");
    }

    @Override
    public Action copy() {
        return new PenUpAction(this.pen);
    }

    @Override
    public void execute() {
        pen.penUp();
    }
}
