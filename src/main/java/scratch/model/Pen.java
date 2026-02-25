package scratch.model;

import javafx.beans.property.*;

public class Pen {
    private final ObjectProperty<Point> position = new SimpleObjectProperty<>(new Point(250, 250));
    private final DoubleProperty angle = new SimpleDoubleProperty(-60);
    private Boolean penIsDown = true;
    private BooleanProperty hasMoved = new SimpleBooleanProperty(false);


    public Point getPosition() {
        return position.get();
    }

    public double getX() { return getPosition().getX(); }
    public double getY() { return getPosition().getY(); }

    public void setPosition(Point position) {
        this.position.set(position);
    }

    public double getAngle() {
        return angle.get();
    }

    public void setAngle(double angle) {
        this.angle.set(angle);
    }

    public void moveForward(int distance) {
        // angle étant exprimé en degré, on le transforme en radians et on ajoute 90° (Math.PI / 2)
        double radians = Math.toRadians(angle.get()) + Math.PI / 2;
        // Par rapport à la position actuelle de la tortue, on calcule alors les différences en X et en Y de la manière suivante :
        double diffX = distance * Math.cos(radians);
        double diffY = -distance * Math.sin(radians);
        double newX = getX() + diffX;
        double newY = getY() + diffY;
        setPosition(new Point(newX, newY));
        System.out.println("move forward executed. new position : " + position.toString());

        hasMoved.set(true);
    }

    public void turnLeft(double angle) {
        setAngle(this.angle.get() - angle);
    }

    public void turnRight(double angle) {
        setAngle(this.angle.get() + angle);
    }

    public void penUp(){
        if (!penIsDown){
            throw new RuntimeException("Le stylo est déjà levé");
        }
        penIsDown = false;
    }

    public void penDown(){
        if (penIsDown){
            throw new RuntimeException("Le stylo est déjà baissé");
        }
        penIsDown = true;
    }

    public ReadOnlyBooleanProperty hasMovedProperty() {
        return hasMoved;
    }
    public ReadOnlyDoubleProperty angleProperty() {
        return angle;
    }
    public ObjectProperty<Point> positionProperty() { return position; }

}
