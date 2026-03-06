package scratch.model;

public class PenDownAction extends AbstractActionWithoutParameter{


    public PenDownAction(Pen pen) {
        super(pen);
        setName("Abaisser stylo");
        setType(Type.PEN_DOWN);
    }

    @Override
    public void execute() {
        pen.penDown();
    }
}
