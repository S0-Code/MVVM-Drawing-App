package scratch.model;

public class PenUpAction extends AbstractActionWithoutParameter{

    public PenUpAction(Pen pen) {
        super(pen);
        setName("Lever stylo");
    }

    @Override
    public void execute() {
        super.execute();
    }
}
