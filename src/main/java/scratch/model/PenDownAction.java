package scratch.model;

public class PenDownAction extends AbstractActionWithoutParameter{


    public PenDownAction(Pen pen) {
        super(pen);
        setName("Abaisser stylo");
        setType(Type.PEN_DOWN);
    }

    public PenDownAction(PenDownAction penDownActionOriginal) {
        this(penDownActionOriginal.getPen());

    }



    @Override
    public void execute() {
        getPen().penDown();
    }

    @Override
    public Action copy() {
        return new PenDownAction(this);
    }

    @Override
    public String getRuntimeError(Sheet sheet) {
        if (sheet.penIsDownProperty().get()) {
            return "Runtime Error";
        }
        return null;
    }
}
