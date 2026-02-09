package scratch.model;

import java.util.ArrayList;
import java.util.List;

public class Sheet {
    private Pen pen;
    private List<Line> lines = new ArrayList<>();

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
