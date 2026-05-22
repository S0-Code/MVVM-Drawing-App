package scratch.model;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;


public abstract class AbstractActionWithoutParameter extends AbstractAction {
    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("Cette action ne prend pas de valeur");

    public AbstractActionWithoutParameter(Pen pen) {
        super(pen);
    }

    @Override
    public String displayName() { return getName(); }

    @Override
    public String displayWithValue() { return getName(); }

    @Override
    public BooleanBinding isValidValueProperty(){
        return Bindings.createBooleanBinding(()->true);
    }

    @Override
    public ReadOnlyStringProperty validationMessageProperty(){
        return validationMessage;
    }

    @Override
    public ObjectProperty<VariableOrLitteral> valueProperty() {
        return null;
    }

    @Override
    public void setValue(VariableOrLitteral value) {
        // rien à faire
    }
}
