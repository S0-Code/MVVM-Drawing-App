package scratch.model;

public class PenDownAction extends AbstractActionWithoutParameter{


    public PenDownAction(Pen pen) {
        super(pen);
        setName("Abaisser stylo");
    }

    @Override
    public void execute() {
        if (!pen.getPenIsDown().getValue()){
            pen.penDown();
        }
        else {
            System.out.println("Le stylo est déjà baissée.");
        }
    }
}
