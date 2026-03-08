package scratch.model;

public class Line {
    private Point departPoint;
    private Point destPoint;

    public Line(Point departPoint, Point destPoint) {
        this.departPoint = departPoint;
        this.destPoint = destPoint;
    }


    public double[] getCoordinates() {
        double[] coordinates =  {
                departPoint.getX(),
                departPoint.getY(),
                destPoint.getX() ,
                destPoint.getY()};
        return coordinates;
    }
}
