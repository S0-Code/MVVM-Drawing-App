package scratch.model;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.collections.ObservableList;

public class EndRepeat extends AbstractActionWithoutParameter{

    public EndRepeat(Pen pen) {
        super(pen);
        setName("End Repeat");
        setType(Type.END_REPEAT);
        setValue(new Literal(1));
    }

    @Override
    public void execute() {

    }

    @Override
    public Action copy() {
        return new EndRepeat(this.getPen());
    }


    @Override
    public boolean closesRepeatBlock() {
        return true;
    }
}
