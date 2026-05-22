package scratch.model;

import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;


public class Sheet {
    private final Pen pen;
    private final ObservableList<Line> lines = FXCollections.observableArrayList();
    private final ObservableList<Line> linesDashes = FXCollections.observableArrayList();

    public Sheet(Pen pen) {
        this.pen = pen;
        pen.positionProperty().addListener((obs, oldP, newP) -> {
            // Si la tortue est en train de se téléporter -> Pointillés
            if (pen.isTeleportingProperty().get()) {
                addLineDashes(new Line(oldP, newP));
            }
            // Sinon, si le stylo est baissé -> Ligne normale
            else if (pen.penIsDownProperty().get()) {
                addLine(new Line(oldP, newP));
            }
        });
    }


    public ReadOnlyObjectProperty<Point> penPositionProperty(){
        return pen.positionProperty();
    }
    public ReadOnlyBooleanProperty penIsDownProperty() {
        return pen.penIsDownProperty();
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

    public void addLineDashes(Line line) {
        linesDashes.add(line);
    }

    public ObservableList<Line> getLinesDashes() {
        return linesDashes;
    }

    public void reset() {
        pen.setPosition(new Point(200,200));
        pen.setAngle(0);
        pen.penDown();
        lines.clear();
        linesDashes.clear();
    }

}
