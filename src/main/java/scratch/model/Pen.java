package scratch.model;

public class Pen {
    private Point position = new Point(0,0);
    private int direction = 0;

    public Point getPosition() {
        return position;
    }

    public void setPosition(Point position) {
        this.position = position;
    }

    public int getDirection() {
        return direction;
    }

    public void setDirection(int direction) {
        this.direction = direction;
    }

    public void moveForward(int distance) {
        setPosition(new Point());
    }

    public void turnLeft(int angle) {
        setDirection(direction - angle);
    }

    public void turnRight(int angle) {
        setDirection(direction + angle);
    }

}
