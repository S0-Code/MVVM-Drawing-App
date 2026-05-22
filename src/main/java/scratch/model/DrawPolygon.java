package scratch.model;

import java.util.ArrayList;
import java.util.List;

public class DrawPolygon extends AbstractActionWithTwoParameters {

    public DrawPolygon(Pen pen) {
        // On passe les NOMS et les limites !
        super(pen, "Taille du côté", 3, 200, "Nb de côtés", 3, 200);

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
}