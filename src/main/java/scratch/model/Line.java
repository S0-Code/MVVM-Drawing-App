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
                departPoint.getX().get(),
                departPoint.getY().get(),
                destPoint.getX().get(),
                destPoint.getY().get()};
        return coordinates;
    }
}
