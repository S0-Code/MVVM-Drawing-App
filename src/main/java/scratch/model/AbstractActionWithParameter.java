package scratch.model;

import javafx.beans.property.*;

import java.util.Map;

public abstract class AbstractActionWithParameter extends AbstractAction{
    private final ObjectProperty<VariableOrLitteral> value = new SimpleObjectProperty<>();

    public AbstractActionWithParameter(Pen pen) {
        super(pen);
    }

    @Override
    public String displayName() { return getName(); }

    @Override
    public String displayWithValue() {
        return getName() + " " + (value.get() != null ? value.get().getName() : "");
    }

    @Override
    public void setValue(VariableOrLitteral value) {
        this.value.set(value);
    }
    @Override
    public ObjectProperty<VariableOrLitteral> valueProperty() {
        return value;
    }


    @Override
    public void execute() {
    }

    @Override
    public String toString() {
        return super.toString() + " " + (value.get() != null ? value.get().getName() : "");
    }

    public void linkToMemory(Map<String, Variable> memory) {
        VariableOrLitteral val = valueProperty().get();
        if (val != null) {
            // Si c'est un Literal, ça renverra le Literal.
            // Si c'est une Variable, ça renverra celle de la Map.
            valueProperty().set(val.linkToMemory(memory));
        }
    }

}
