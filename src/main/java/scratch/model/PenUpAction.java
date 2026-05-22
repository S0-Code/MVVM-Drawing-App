package scratch.model;

public class PenUpAction extends AbstractActionWithoutParameter{

    public PenUpAction(Pen pen) {
        super(pen);
        setName("Lever stylo");
        setType(Type.PEN_UP);
    }

    public PenUpAction(PenUpAction penUpActionOriginal) {
        this(penUpActionOriginal.getPen());

    }



    @Override
    public void execute() {
        getPen().penUp();
    }

    @Override
    public Action copy() {
        return new PenUpAction(this);
    }

    @Override
    public String getRuntimeError(Sheet sheet) {
        if (!sheet.penIsDownProperty().get()) {
            return "Runtime Error";
        }
        return null;
    }
}
