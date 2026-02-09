package scratch.model;

public class Catalog extends AbstractActionsList{



    Catalog(){
        Pen pen = new Pen();
        Action moveForward = new MoveForwardAction(pen);
        actions.add(moveForward);
        Action turnLeft = new TurnLeftAction(pen);
        actions.add(turnLeft);
        Action turnRight = new TurnRightAction(pen);
        actions.add(turnRight);
        Action penUp = new PenUpAction(pen);
        actions.add(penUp);
        Action penDown = new PenDownAction(pen);
        actions.add(penDown);
    }

//    private static ObservableList<Action> actions = FXCollections.observableArrayList(
//            new Action(),
//            new Action(),
//            new Action(),
//            new Action(),
//            new Action()
//    );
}
