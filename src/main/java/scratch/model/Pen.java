package scratch.model;

import javafx.beans.property.*;

public class Pen {
    private final ObjectProperty<Point> position = new SimpleObjectProperty<>(new Point(200, 200));
    private final DoubleProperty angle = new SimpleDoubleProperty(0);

    private final BooleanProperty penIsDown = new SimpleBooleanProperty(true);

    private final BooleanProperty isTeleporting = new SimpleBooleanProperty(false);


    public Point getPosition() {
        return position.get();
    }

    public ReadOnlyDoubleProperty getX() { return getPosition().getX(); }
    public ReadOnlyDoubleProperty getY() { return getPosition().getY(); }


    public ReadOnlyBooleanProperty isTeleportingProperty() {
        return isTeleporting;
    }

    public void setPosition(Point position) {
        this.position.set(position);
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
        double newX = getX().get() + diffX;
        double newY = getY().get() + diffY;
        setPosition(new Point(newX, newY));
    }

    public void turnLeft(double angle) {
        setAngle(this.angle.get() + angle);
    }

    public void turnRight(double angle) {
        setAngle(this.angle.get() - angle);
    }

    public void penUp(){

        penIsDown.set(false);
    }

    public void penDown(){

        penIsDown.set(true);
    }

    public void teleportTo(Point point) {
        isTeleporting.set(true);
        setPosition(point);
        isTeleporting.set(false);
    }


    public ReadOnlyDoubleProperty angleProperty() {
        return angle;
    }
    public ObjectProperty<Point> positionProperty() { return position; }
    public ReadOnlyBooleanProperty penIsDownProperty() {
        return penIsDown;
    }

}
