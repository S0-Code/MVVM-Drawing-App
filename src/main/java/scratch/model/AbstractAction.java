package scratch.model;

public class AbstractAction implements Action{

    Pen pen;

    public AbstractAction(Pen pen) {
        this.pen = pen;
    }

    @Override
    public void execute() {

    }
}
