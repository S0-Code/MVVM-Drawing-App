package scratch.model;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringProperty;

import java.util.List;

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
        return Bindings.createBooleanBinding(()->{
            VariableOrLitteral v = valueProperty().get();
            return v!=null && v.isValid(1,100);
        }, valueProperty());
    }

    @Override
    public Action copy() {
        Action action = new Repeat(getPen());
        action.setValue(this.valueProperty().get().copy());
        return action;
    }

    @Override
    public ReadOnlyStringProperty validationMessageProperty() {
        return null;
    }

    @Override
    public boolean opensRepeatBlock() {
        return true;
    }

    @Override
    public String getRepeatCounterVariableName() {
        VariableOrLitteral value = valueProperty().get();
        List<String> names = value == null ? List.of() : value.getReferencedVariableNames();
        return names.isEmpty() ? null : names.get(0);
    }
}
