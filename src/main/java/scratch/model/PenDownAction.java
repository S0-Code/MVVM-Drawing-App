package scratch.model;

public class PenDownAction extends AbstractActionWithoutParameter{


    public PenDownAction(Pen pen) {
        super(pen);
        setName("Abaisser stylo");
        setType(Type.PEN_DOWN);
    }

    public PenDownAction(PenDownAction penDownActionOriginal) {
        super(penDownActionOriginal.getPen());
        setName(penDownActionOriginal.getName());
        setType(penDownActionOriginal.getType());
    }
    @Override
    public Action copy() {
        return new PenDownAction(this.getPen());
    }

    @Override
    public void execute() {
        getPen().penDown();
    }
}
