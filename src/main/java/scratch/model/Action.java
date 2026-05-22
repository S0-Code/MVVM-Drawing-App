package scratch.model;

import javafx.beans.Observable;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;

import java.util.List;
import java.util.Map;

public interface Action {
    BooleanBinding isValidValueProperty();

    String displayName();

    String displayWithValue();

    void execute();

    Action copy();

    ObjectProperty<VariableOrLitteral> valueProperty();

    void setValue(VariableOrLitteral value);

    // --- GESTION D'UN DEUXIÈME PARAMÈTRE
    default ObjectProperty<VariableOrLitteral> secondaryValueProperty() {
        return null;
    }

    default void setSecondaryValue(VariableOrLitteral value) {}

    // Par défaut, une action ne fait rien si on essaie de lui définir une cible.
    // Seules les actions concernées (VarAssignment, IncrementVariable) redéfiniront cette méthode.
    default void setTargetVariable(Variable variable) {}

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

    // Modifie la cible (ignoré par défaut pour les actions simples)
    default void setTargetVariableName(String name) {}

    // Le Program donnera sa Map à l'action pour qu'elle s'y branche
    default void linkToMemory(Map<String, Variable> memory) {}

// --- GESTION DES SAUTS POUR L'INTERFACE (POINTEUR D'INSTRUCTION) ---

    // Permet de lier un "Répéter" avec son "Fin Répéter"
    default void setMatchingIndex(int index) {}
    default int getMatchingIndex() { return -1; }

    // Demande au Répéter s'il doit faire un tour de plus
    default boolean shouldRepeat() { return false; }

    // Demande au Répéter s'il doit entrer dans la boucle (si valeur > 0)
    default boolean shouldEnterLoop() { return true; }

// --- GESTION DES ERREURS RUNTIME ---
    default String getRuntimeError(Sheet sheet) {
        return null;
    }
}

