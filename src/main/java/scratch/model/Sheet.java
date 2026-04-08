package scratch.model;

import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;


public class Sheet {
    private final Pen pen;
    private final ObservableList<Line> lines = FXCollections.observableArrayList();

    public Sheet(Pen pen) {
        this.pen = pen;
        pen.positionProperty().addListener((obs, oldP, newP) -> {
            if (pen.getPenIsDown())
                addLine(new Line(oldP, newP));
        });
    }


    public ReadOnlyObjectProperty<Point> penPositionProperty(){
        return pen.positionProperty();
    }

    public ReadOnlyDoubleProperty penAngleProperty() {
        return pen.angleProperty();
    }

    public void addLine(Line line) {
        lines.add(line);
    }

    public ObservableList<Line> getLines() {
        return lines;
    }

    public void reset() {
        pen.setPosition(new Point(250,250));
        pen.setAngle(0);
        pen.penDown();
        lines.clear();
    }

}
