package scratch.model;

import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;

import java.util.List;
import java.util.Map;

public class VarDeclaration extends AbstractActionWithParameter {

    // On stocke la variable de manière fortement typée !
    private Variable declaredVariable;

    private final ReadOnlyStringWrapper validationMessage =
            new ReadOnlyStringWrapper("Le nom de la variable est invalide.");

    public VarDeclaration(Pen pen) {
        super(pen);
        setName("Déclaration variable");
        setType(Type.VAR_DECLARATION);

        // Initialisation de notre variable typée
        this.declaredVariable = new Variable("");
        // On la passe au parent pour la compatibilité de l'interface
        setValue(this.declaredVariable);
    }

    @Override
    public void execute() {
        // On manipule directement notre objet typé.
        declaredVariable.setStoredValue(0);
    }

    @Override
    public void linkToMemory(Map<String, Variable> memory) {
        if (declaredVariable != null) {
            String name = declaredVariable.getName();
            if (name != null && !name.trim().isEmpty()) {
                // 1. On s'assure qu'elle existe dans la mémoire
                memory.putIfAbsent(name, new Variable(name, 0));

                // 2. On remplace notre boîte locale par la boîte officielle de la mémoire
                this.declaredVariable = memory.get(name);

                // 3. On met à jour la propriété pour la Vue
                valueProperty().set(this.declaredVariable);
            }
        }
    }

    @Override
    public Observable[] getObservables() {
        return new Observable[]{ valueProperty(), declaredVariable.nameProperty() };
    }

    @Override
    public BooleanBinding isValidValueProperty() {
        return Bindings.createBooleanBinding(
                // On délègue directement la validation à l'objet Variable (qui a la regex)
                () -> declaredVariable.isValid(0, 0),
                declaredVariable.nameProperty()
        );
    }

    @Override
    public Action copy() {
        VarDeclaration copy = new VarDeclaration(getPen());
        // On copie le nom proprement
        copy.declaredVariable.setName(this.declaredVariable.getName());
        return copy;
    }

    @Override
    public ReadOnlyStringProperty validationMessageProperty() {
        return validationMessage;
    }

    @Override
    public String displayWithValue() {
        return getName() + " " + declaredVariable.getName();
    }

    @Override
    public boolean isVariableDeclaration() {
        return true;
    }

    @Override
    public String getDeclaredVariableName() {
        return declaredVariable.getName();
    }

    @Override
    public List<String> getUsedVariableNames() {
        return List.of();
    }

    @Override
    public List<String> getWrittenVariableNames() {
        return List.of();
    }

    @Override
    public void setTargetVariableName(String name) {
        if (declaredVariable != null) declaredVariable.setName(name);
    }

    @Override
    public String getTargetVariableName() {
        return declaredVariable != null ? declaredVariable.getName() : "";
    }

}