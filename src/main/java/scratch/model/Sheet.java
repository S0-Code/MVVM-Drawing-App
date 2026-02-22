package scratch.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;


public class Sheet {
    private Pen pen;
    private ObservableList<Line> lines = FXCollections.observableArrayList();

    public Sheet(Pen pen) {
        this.pen = pen;
    }

    public void addLine(Line line) {

        lines.add(line);
    }

    public void reset() {
        lines.clear();
    }
}
