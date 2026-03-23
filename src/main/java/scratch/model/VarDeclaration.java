package scratch.model;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringProperty;

public class VarDeclaration extends AbstractActionWithParameter{


    public VarDeclaration(String varName) {
        super(super.getPen());
        setName("");
        setValue(0);
    }

    @Override
    public void execute() {
        super.execute();
    }

    @Override
    public void setName(String name) {
        super.setName(name);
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
