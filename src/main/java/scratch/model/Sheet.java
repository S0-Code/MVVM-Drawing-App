package scratch.model;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;


public class Sheet {
    private Pen pen;
    private ObservableList<Line> lines = FXCollections.observableArrayList();

    public Sheet(Pen pen) {
        this.pen = pen;
        pen.positionProperty().addListener((obs, oldP, newP) -> {
            System.out.println("la sheet a capté un changement de position du pen");
            addLine(new Line(oldP, newP));
        });
    }

    public Point penPosition() {
        return pen.getPosition();
    }

    public ObjectProperty<Point> penPositionProperty(){
        return pen.positionProperty();
    }

    public void addLine(Line line) {
        lines.add(line);
    }

    public ObservableList<Line> getLines() {
        return lines;
    }

    public void reset() {
        lines.clear();
    }
}
