package scratch.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

public class Pen {
    private Point position = new Point(0,0);
    private double direction = 0;
    private Boolean penIsDown = true;
    private BooleanProperty hasMoved = new SimpleBooleanProperty(false);

    public Pen() {

    }

    public Point getPosition() {
        return position;
    }

    public void setPosition(Point position) {
        this.position = position;
    }

    public double getDirection() {
        return direction;
    }

    public void setDirection(double direction) {
        this.direction = direction;
    }

    public void moveForward(int distance) {
        double newX = position.getX() + distance * Math.cos(direction);
        double newY = position.getY() + distance * Math.sin(direction);
        setPosition(new Point(newX, newY));

        hasMoved.set(true);
    }

    public void turnLeft(double angle) {
        setDirection(direction - angle);
    }

    public void turnRight(double angle) {
        setDirection(direction + angle);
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
}
