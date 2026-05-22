package scratch.model;

public class Teleportation extends AbstractActionWithTwoParameters {

    public Teleportation(Pen pen) {
        super(pen, "X", -1000, 1000, "Y", -1000, 1000);

        setName("Téléportation ");
        setValue(new Literal(0));
        setSecondaryValue(new Literal(0));
        setType(Type.TELEPORTATION);
    }

    Teleportation(Teleportation teleportationOriginal) {
        this(teleportationOriginal.getPen());
        setValue(teleportationOriginal.valueProperty().get());
        setSecondaryValue(teleportationOriginal.secondaryValueProperty().get());
    }

    @Override
    public void execute() {
        double userX = valueProperty().get().resolve();
        double userY = secondaryValueProperty().get().resolve();

        // Traduction : Coordonnées Utilisateur -> Coordonnées Canvas
        double canvasX = userX + 200;
        double canvasY = 200 - userY;


        getPen().teleportTo(new Point(canvasX, canvasY));
    }

    @Override
    public String getRuntimeError(Sheet sheet) {
        VariableOrLitteral valX = valueProperty().get();
        VariableOrLitteral valY = secondaryValueProperty().get();

        if (valX != null && valY != null) {
            // On convertit aussi ici pour comparer avec la vraie position du stylo
            double targetCanvasX = valX.resolve() + 200;
            double targetCanvasY = 200 - valY.resolve();

            double currentCanvasX = getPen().getX().get();
            double currentCanvasY = getPen().getY().get();

            // Calcul de la distance sur le Canvas
            double diffX = Math.abs(targetCanvasX - currentCanvasX);
            double diffY = Math.abs(targetCanvasY - currentCanvasY);

            if (diffX < 10 && diffY < 10) {
                return "Erreur exécution : Téléportation trop courte (< 10).";
            }
        }
        return null;
    }

    @Override
    public Action copy() {
        return new Teleportation(this);
    }
}