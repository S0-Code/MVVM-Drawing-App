package scratch.model;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringProperty;

public class VarAssignment extends AbstractActionWithParameter{

    private Variable variable;

    VarAssignment(Variable variable){
        this.variable = variable;
    }

    @Override
    public void setType(Type type) {
        super.setType(type);
    }

    @Override
    public void execute() {
        setValue();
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
