package scratch.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Catalog {
    private static Pen pen = new Pen();

     private static ObservableList<Action> actions = FXCollections.observableArrayList(
             new VarDeclaration(pen),
             new VarAssignment(pen),
             new IncrementVariable(pen),
             new MoveForwardAction(pen),
             new TurnLeftAction(pen),
             new TurnRightAction(pen),
             new Repeat(pen),
             new EndRepeat(pen),
             new PenUpAction(pen),
             new PenDownAction(pen),
             new Teleportation(pen),
             new DrawPolygon(pen),
             new DrawRectangle(pen)
     );

    public static Pen getPen() {
        return pen;
    }

    public static ObservableList<Action> getActions() {
        return FXCollections.unmodifiableObservableList(actions);
    }

    public static Action getAction(int idx) {
        return (idx >= 0 && idx < actions.size()) ? actions.get(idx) : null;
    }

}
