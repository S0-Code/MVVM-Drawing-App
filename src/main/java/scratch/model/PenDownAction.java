package scratch.model;

public class PenDownAction extends AbstractActionWithoutParameter{


    public PenDownAction(Pen pen) {
        super(pen);
        setName("Abaisser stylo");
    }

    @Override
    public void execute() {
        super.execute();
    }
}
