package scratch.model;

public class Pen {
    private Point position = new Point(0,0);
    private double direction = 0;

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
    }

    public void turnLeft(double angle) {
        setDirection(direction - angle);
    }

    public void turnRight(double angle) {
        setDirection(direction + angle);
    }

}
