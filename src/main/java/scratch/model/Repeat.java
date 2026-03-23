package scratch.model;

import javafx.beans.Observable;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Repeat extends AbstractActionWithParameter{

    private ObservableList<Action> repeatActions = FXCollections.observableArrayList(
            item -> {
                if(item.valueProperty() != null)
                    return new Observable[]{ item.valueProperty() };
                else
                    return new Observable[]{};
            }
    );

    public Repeat(Pen pen) {
        super(pen);
    }

    @Override
    public void execute() {
        super.execute();
    }

    @Override
    public BooleanBinding isValidValueProperty() {
        return null;
    }

    @Override
    public Action copy() {
        return null;
    }

    @Override
    public ReadOnlyStringProperty validate() {
        return null;
    }
}
