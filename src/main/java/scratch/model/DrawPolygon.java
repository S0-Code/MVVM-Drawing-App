package scratch.model;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;

import java.util.ArrayList;
import java.util.List;

public class DrawPolygon extends AbstractActionWithTwoParameters{

    private final int MIN_VALUE = 3;
    private final int MAX_VALUE = 200;
    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("La valeur doit être comprise entre " + MIN_VALUE + " et " + MAX_VALUE);

    public DrawPolygon(Pen pen) {
        super(pen);

        setName("Polygone ");
        setValue(new Literal(20));
        setSecondaryValue(new Literal(6));
        setType(Type.DRAW_POLYGON);
    }

    DrawPolygon(DrawPolygon drawPolygonOriginal) {
        this(drawPolygonOriginal.getPen());
        setValue(drawPolygonOriginal.valueProperty().get());
        setSecondaryValue(drawPolygonOriginal.secondaryValueProperty().get());
    }

    @Override
    public String displayWithValue() {
        return getName() + ": " + valueProperty().get() + ", " + secondaryValueProperty().get();
    }

    @Override
    protected int getMin1() {
        return MIN_VALUE;
    }

    @Override
    protected int getMax1() {
        return MAX_VALUE;
    }

    @Override
    protected int getMin2() {
        return MIN_VALUE;
    }

    @Override
    protected int getMax2() {
        return MAX_VALUE;
    }

    private static List<double[]> getPolygonLines(double x, double y, double angle, int size, int num) {
        List<double[]> lines = new ArrayList<>();

        double currentAngle = Math.toRadians(angle);
        double stepAngle = 2 * Math.PI / num;

        double currentX = x;
        double currentY = y;

        for (int i = 0; i < num; i++) {
            double nextX = currentX + size * Math.cos(currentAngle);
            double nextY = currentY + size * Math.sin(currentAngle);

            lines.add(new double[]{ currentX, currentY, nextX, nextY });

            currentX = nextX;
            currentY = nextY;

            currentAngle += stepAngle;
        }

        return lines;
    }

    private void makePolygone(){

//        Les paramètres x et y correspondent à la position de la tortue, angle correspond à sa direction,
//        size à la taille du côté du polygone et num, au nombre de côtés du polygone

        double x = getPen().getX().get();
        double y = getPen().getY().get();
        double angle = getPen().angleProperty().get();
        int size = valueProperty().get().resolve();
        int num = secondaryValueProperty().get().resolve();

        List<double[]> lines = getPolygonLines(x,y,angle,size,num);

//        Voici une méthode qui retourne la liste des lignes du polygone.Chaque ligne contient quatre entiers :
//        les deux premiers correspondent aux coordonnées (x,y) du point de départ du segment
//        et les deux derniers aux coordonnées du point d'arrivée.

        for (double [] line : lines){
            Point firstPoint = new Point(line[0], line[1]);
            Point secondPoint = new Point(line[2], line[3]);
            getPen().setPosition(firstPoint);
            getPen().setPosition(secondPoint);
        }
    }

    @Override
    public void execute() {

        if (!getPen().penIsDownProperty().get()){
            getPen().penDown();
            makePolygone();
            getPen().penUp();
        }else makePolygone();

    }


    @Override
    public Action copy() {
        return new DrawPolygon(this);
    }

    @Override
    public ReadOnlyStringProperty validationMessageProperty(){
        return validationMessage;
    }

    @Override
    public String getRuntimeError(Sheet sheet) {
        VariableOrLitteral valueObj = valueProperty().get();
        VariableOrLitteral secondValueObj = secondaryValueProperty().get();
        if (valueObj != null && secondValueObj != null) {
            int cote = valueObj.resolve();
            int longueur = secondValueObj.resolve();
            if (cote > MAX_VALUE || cote< MIN_VALUE || longueur > MAX_VALUE || longueur< MIN_VALUE) {
                return "Runtime Error";
            }
        }
        return null;
    }
}
