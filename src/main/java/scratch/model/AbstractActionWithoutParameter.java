package scratch.model;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleIntegerProperty;

public abstract class AbstractActionWithoutParameter extends AbstractAction {
    public AbstractActionWithoutParameter(Pen pen) {
        super(pen);
    }
    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("Cette action ne prend pas de valeur");
    @Override
    public String displayName() { return getName(); }

    @Override
    public String displayWithValue() { return getName(); }

    @Override
    public BooleanBinding isValidValueProperty(){
        return Bindings.createBooleanBinding(()->true);
    }

    @Override
    public ReadOnlyStringProperty validate(){
        return validationMessage;
    }

    @Override
    public ReadOnlyIntegerProperty valueProperty() {
        return null;
    }
}
