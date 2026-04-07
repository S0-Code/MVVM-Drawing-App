package scratch.model;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Program {
    private IntegerProperty currentIndex = new SimpleIntegerProperty(-1);
    private BooleanProperty isValidProgram = new SimpleBooleanProperty(true);
    private BooleanProperty isExecuting = new SimpleBooleanProperty(false);
    private final BooleanProperty changedWhileExecuting = new SimpleBooleanProperty(false);
    private ObservableList<Action> choosenActions = FXCollections.observableArrayList(
            Action::getObservables
    );
    private final Map<String, Variable> variables = new HashMap<>();

    // À ajouter en haut avec tes autres attributs
    private final ObservableList<Variable> memoryVariables = FXCollections.observableArrayList();

    // À ajouter pour que le ViewModel puisse la récupérer
    public ObservableList<Variable> getMemoryVariables() {
        return memoryVariables;
    }


    public Program() {
        choosenActions.addListener((ListChangeListener<Action>) change -> {
            isValidProgram.set(validateProgram());
            if (isExecuting.get()) {
                changedWhileExecuting.set(true);
            }
        });
        currentIndex.addListener((obs, oldVal, newVal) -> {
            if(newVal.intValue() < 0 || newVal.intValue() >= choosenActions.size()) {
                isExecuting.set(false);
            } else {
                isExecuting.set(true);
            }
        });
    }

    private boolean validateProgram() {
        boolean penIsDown = true;
        boolean errorInValue = false;
        int index = 0;
        while (index < choosenActions.size() && !errorInValue ) {
            Action action = choosenActions.get(index);
            if (action.getType().equals(Type.PEN_UP)) {
                if (!penIsDown)
                    return false;
                else
                    penIsDown = false;
            }
            if (action.getType().equals(Type.PEN_DOWN)) {
                if (penIsDown)
                    return false;
                else
                    penIsDown = true;
            }

            if (!action.isValidValueProperty().get())
                errorInValue = true;




            ++index;
        }
        return !errorInValue;

    }
    public ReadOnlyBooleanProperty isValidProgramProperty() {
        return isValidProgram;
    }

    public ObservableList<Action> getchoosenActions() {
        return FXCollections.unmodifiableObservableList(choosenActions);
    }
    public ObservableList<Action> choosenActionsProperty() {
        return choosenActions;
    }

    public void addAction(int catalogIndex) {
        Action action = Catalog.getAction(catalogIndex);
        if (action != null) {
            Action copy = action.copy();
            int insertPos = currentIndex.get() + 1;

            if (insertPos > 0 && insertPos <= choosenActions.size()) {
                choosenActions.add(insertPos, copy);
            } else {
                choosenActions.add(copy); // Ajout à la fin si rien n'est sélectionné
            }
        }
    }

    public void upAction(int index) {
        if (index > 0 && index < choosenActions.size()) {
            Action action = choosenActions.set(index, choosenActions.get(index - 1));
            choosenActions.set(index - 1, action);
        }
    }

    public void downAction(int index) {
        if (index >= 0 && index < choosenActions.size() -1) {
            Action action = choosenActions.set(index, choosenActions.get(index + 1));
            choosenActions.set(index + 1, action);
        }
    }

    public void duplicateAction(int index) {
        Action action = choosenActions.get(index);
        choosenActions.add(action.copy());
    }

    public void removeAction(int index) {
        if (index >= 0 && index < choosenActions.size()) {
            choosenActions.remove(index);
        }
    }

    public void clearActions() {
        choosenActions.clear();
    }

    public void next() {
        if (currentIndex.get() >= 0 && currentIndex.get() < choosenActions.size()){
            Action action = choosenActions.get(currentIndex.get());
            action.execute();
            currentIndex.set(currentIndex.get() +1);
        }

    }

    public void loadActions() {
        currentIndex.set(-1); // <-- On met à -1 comme dans le constructeur de base
        changedWhileExecuting.set(false);
        variables.clear(); // On vide la mémoire
        memoryVariables.clear(); // On vide la liste UI

        // On distribue les références
        for (Action action : choosenActions) {
            action.linkToMemory(variables);
        }

        // On transfère les variables uniques de la Map vers la liste UI
        memoryVariables.addAll(variables.values());

        // On est prêt à lire la 1ère action
        currentIndex.set(0);
    }

    public void execute() {
        next();
    }

    public int nbChoosenActions() {
        return choosenActions.size();
    }

    public ReadOnlyIntegerProperty currentIndexProperty() {
        return currentIndex;
    }

//    public void addActionFromString(String line) {
//        String[] parts = line.trim().split(";");
//        Type type = Type.valueOf(parts[0]);
//        VariableOrLitteral value = null;
//
//        if (parts.length > 1) {
//            String raw = parts[1].trim();
//
//            if (raw.matches("-?\\d+")) {
//                value = new Literal(Integer.parseInt(raw));
//            } else {
//                value = new Variable(raw);
//            }
//        }
//
//        switch (type) {
//            case MOVE_FORWARD ->  {
//                MoveForwardAction actionFromCatalog = (MoveForwardAction) Catalog.getAction(0);
//                MoveForwardAction copy = new MoveForwardAction(actionFromCatalog);
//                copy.setValue(value);
//                choosenActions.add(copy);
//            }
//            case TURN_LEFT ->  {
//                TurnLeftAction actionFromCatalog = (TurnLeftAction) Catalog.getAction(1);
//                TurnLeftAction copy = new TurnLeftAction(actionFromCatalog);
//                copy.setValue(value);
//                choosenActions.add(copy);
//            }
//            case TURN_RIGHT ->  {
//                TurnRightAction actionFromCatalog = (TurnRightAction) Catalog.getAction(2);
//                TurnRightAction copy = new TurnRightAction(actionFromCatalog);
//                copy.setValue(value);
//                choosenActions.add(copy);
//            }
//            case PEN_UP -> {
//                PenUpAction actionFromCatalog = (PenUpAction) Catalog.getAction(3);
//                PenUpAction copy = new PenUpAction(actionFromCatalog);
//                choosenActions.add(copy);
//            }
//            case PEN_DOWN -> {
//                PenDownAction actionFromCatalog = (PenDownAction) Catalog.getAction(4);
//                PenDownAction copy = new PenDownAction(actionFromCatalog);
//                choosenActions.add(copy);
//            }
//
//        }
//
//    }

    public void addActionFromString(String line) {
        String[] parts = line.trim().split(";");
        Type type = Type.valueOf(parts[0]);

        Action catalogAction = Catalog.getActions().stream()
                .filter(a -> a.getType() == type)
                .findFirst()
                .orElse(null);


        if (catalogAction != null) {
            Action copy = catalogAction.copy();

            if (parts.length == 3) {
                // Ex: VAR_ASSIGNMENT;nb;45
                // Le polymorphisme fait le travail : si l'action n'a pas de cible, la méthode est ignorée !
                copy.setTargetVariable(new Variable(parts[1].trim()));
                copy.setValue(parseValue(parts[2].trim()));
            } else if (parts.length == 2) {
                // Ex: MOVE_FORWARD;30  ou  VAR_DECLARATION;nb
                copy.setValue(parseValue(parts[1].trim()));
            }
            // Si parts.length == 1 (Ex: PEN_UP;), on n'a rien à configurer.

            choosenActions.add(copy);
        }
    }

    // Méthode utilitaire pour générer le bon objet
    private VariableOrLitteral parseValue(String raw) {
        if (raw.matches("-?\\d+")) {
            return new Literal(Integer.parseInt(raw));
        } else {
            return new Variable(raw);
        }
    }

    public List<String> toFileLines() {
        List<String> lines = new ArrayList<>();

        for (Action action : choosenActions) {
            lines.add(actionToString(action));
        }

        return lines;
    }

//    private String actionToString(Action action) {
//        if (action.getType().equals(Type.PEN_UP) || action.getType().equals(Type.PEN_DOWN)) {
//            return action.getType() + ";0";
//        } else {
//            VariableOrLitteral value = action.valueProperty().get();
//            return action.getType() + ";" + (value != null ? value.getName() : "");
//        }
//    }

    private String actionToString(Action action) {
        Type type = action.getType();

        // 1. Actions sans paramètre (Stylo et Fin de boucle)
        if (type == Type.PEN_UP || type == Type.PEN_DOWN || type == Type.END_REPEAT) {
            return type.name() + ";"; // Plus de ;0 !
        }
        // 2. Actions à DEUX paramètres (Cible et Valeur)
        else if (type == Type.VAR_ASSIGNMENT || type == Type.INCREMENT_VARIABLE) {
            VariableOrLitteral value = action.valueProperty().get();
            return type.name() + ";" + action.getTargetVariableName() + ";" + (value != null ? value.getName() : "");
        }
        // 3. Actions à UN paramètre (Avancer, Tourner, Repeat, Declaration)
        else {
            VariableOrLitteral value = action.valueProperty().get();
            return type.name() + ";" + (value != null ? value.getName() : "");
        }
    }


    public void resetCurrentindex() {
        currentIndex.set(-1);
        changedWhileExecuting.set(false);
        variables.clear();
    }

    public void updateActionValue(int index, VariableOrLitteral newVal) {
        Action action = choosenActions.get(index);
        action.setValue(newVal);

        isValidProgram.set(validateProgram());

        if (isExecuting.get()) {
            changedWhileExecuting.set(true);
        }
    }


    public ReadOnlyBooleanProperty changedWhileExecutingProperty() {
        return changedWhileExecuting;
    }


    public void updateActionVariableName(int index, String varName) {
        Action action = choosenActions.get(index);
        // Polymorphisme pur : met à jour la cible
        action.setTargetVariableName(varName);

        isValidProgram.set(validateProgram());
        if (isExecuting.get()) {
            changedWhileExecuting.set(true);
        }
    }

    public Variable getOrCreateVariable(String name) {
        if (!variables.containsKey(name)) {
            variables.put(name, new Variable(name, 0));
        }

        return variables.get(name);
    }

}
