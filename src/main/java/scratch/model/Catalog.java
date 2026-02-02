package scratch.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Catalog extends AbstractActionsList{

    Catalog(){
        Action moveForward = new moveForwardAction();
        actions.add(moveForward);
        Action turnLeft = new turnLeftAction();
        actions.add(turnLeft);
        Action turnRight = new turnRightAction();
        actions.add(turnRight);
        Action penUp = new penUpAction();
        actions.add(penUp);
        Action penDown = new penDownAction();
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
