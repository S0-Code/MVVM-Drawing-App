package scratch.model;

public class PenUpAction extends AbstractActionWithoutParameter{

    public PenUpAction(Pen pen) {
        super(pen);
        setName("Lever stylo");
        setType(Type.PEN_UP);
    }

    public PenUpAction(PenUpAction penUpActionOriginal) {
        super(penUpActionOriginal.getPen());
        setName(penUpActionOriginal.getName());
        setType(penUpActionOriginal.getType());
    }

    @Override
    public Action copy() {
        return new PenUpAction(this.getPen());
    }

    @Override
    public void execute() {
        getPen().penUp();
    }
}
