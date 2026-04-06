package scratch.model;

import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Repeat extends AbstractActionWithParameter{

//    private ObservableList<Action> repeatActions = FXCollections.observableArrayList(
//            item -> {
//                if(item.valueProperty() != null)
//                    return new Observable[]{ item.valueProperty() };
//                else
//                    return new Observable[]{};
//            }
//    );

    public Repeat(Pen pen) {
        super(pen);
        setName("Repeat");
        setType(Type.REPEAT);
        setValue(new Literal(1));
    }

    @Override
    public void execute() {
    //ne fais rien
    }

    @Override
    public BooleanBinding isValidValueProperty() {
        return Bindings.createBooleanBinding(() -> true);
    }

    @Override
    public Action copy() {
        Action action = new Repeat(getPen());
        action.setValue(this.valueProperty().get().copy());
        return action;
    }

    @Override
    public ReadOnlyStringProperty validate() {
        return null;
    }
}
