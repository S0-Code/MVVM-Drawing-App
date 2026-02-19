package scratch.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Catalog {
    private static Pen pen = new Pen();

     private static ObservableList<Action> actions = FXCollections.observableArrayList(
             new MoveForwardAction(pen),
             new TurnLeftAction(pen),
             new TurnRightAction(pen),
             new PenUpAction(pen),
             new PenDownAction(pen)
     );


//    Catalog(){
//        Pen pen = new Pen();
//        Action moveForward = new MoveForwardAction(pen);
//        actions.add(moveForward);
//        Action turnLeft = new TurnLeftAction(pen);
//        actions.add(turnLeft);
//        Action turnRight = new TurnRightAction(pen);
//        actions.add(turnRight);
//        Action penUp = new PenUpAction(pen);
//        actions.add(penUp);
//        Action penDown = new PenDownAction(pen);
//        actions.add(penDown);
//    }

    public static ObservableList<Action> getActions() {
        return FXCollections.unmodifiableObservableList(actions);
    }

    public static Action getAction(int idx) {

        return (idx >= 0 && idx < actions.size()) ? actions.get(idx) : null;
    }

    //    private static ObservableList<Action> actions = FXCollections.observableArrayList(
//            new Action(),
//            new Action(),
//            new Action(),
//            new Action(),
//            new Action()
//    );
}
