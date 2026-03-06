package scratch.model;

public class PenUpAction extends AbstractActionWithoutParameter{

    public PenUpAction(Pen pen) {
        super(pen);
        setName("Lever stylo");
        setType(Type.PEN_UP);
    }

    @Override
    public void execute() {
        pen.penUp();
    }
}
