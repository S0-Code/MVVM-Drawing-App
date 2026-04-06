package scratch.model;

import javafx.beans.Observable;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;

import java.util.List;

public interface Action {
    BooleanBinding isValidValueProperty();

    String displayName();

    String displayWithValue();

    void execute();

    Action copy();

    ObjectProperty<VariableOrLitteral> valueProperty();

    void setValue(VariableOrLitteral value);

    ReadOnlyStringProperty validationMessageProperty();

    Type getType();

    default Observable[] getObservables() {
        return new Observable[]{};
    }

    default boolean isVariableDeclaration() {
        return false;
    }

    default String getDeclaredVariableName() {
        return null;
    }

    default List<String> getUsedVariableNames() {
        VariableOrLitteral value = valueProperty() == null ? null : valueProperty().get();
        return value == null ? List.of() : value.getReferencedVariableNames();
    }

    default boolean opensRepeatBlock() {
        return false;
    }

    default boolean closesRepeatBlock() {
        return false;
    }

    default String getRepeatCounterVariableName() {
        return null;
    }

    default List<String> getWrittenVariableNames() {
        return List.of();
    }

    default String getTargetVariableName() {
        return null;
    }
}
