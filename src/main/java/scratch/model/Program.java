package scratch.model;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

import java.util.*;

public class Program {
    private IntegerProperty currentIndex = new SimpleIntegerProperty(-1);
    private BooleanProperty isValidProgram = new SimpleBooleanProperty(true);
    private BooleanProperty isExecuting = new SimpleBooleanProperty(false);
    private final BooleanProperty changedWhileExecuting = new SimpleBooleanProperty(false);
    private ObservableList<Action> choosenActions = FXCollections.observableArrayList(
            Action::getObservables
    );
    private final Map<String, Variable> variables = new HashMap<>();

    private final ObservableList<Variable> memoryVariables = FXCollections.observableArrayList();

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
            if (newVal.intValue() < 0 || newVal.intValue() >= choosenActions.size()) {
                isExecuting.set(false);
            } else {
                isExecuting.set(true);
            }
        });
    }

    private boolean validateProgram() {
        boolean penIsDown = true;
        boolean declarationPhase = true;
        int loopDepth = 0;
        Set<String> declaredVariables = new HashSet<>();

        for (int index = 0; index < choosenActions.size(); index++) {
            Action action = choosenActions.get(index);
            //Avant d'utiliser une variable on vérifie qu'elle a bien été déclarée
            if (action.getType().equals(Type.VAR_DECLARATION)) {
                String declaredName = action.getTargetVariableName();
                if (declaredName == null || declaredName.isBlank()) {
                    return false;
                }

                declaredName = declaredName.trim();

                // Interdit de déclarer plusieurs fois une variable du même nom
                if (declaredVariables.contains(declaredName)) {
                    return false;
                }

                declaredVariables.add(declaredName);
            }else {
                for (String varName : action.getUsedVariableNames()) {
                    if (varName != null && !varName.isBlank() && !declaredVariables.contains(varName)) {
                        return false;
                    }
                }
            }

            // Les déclarations doivent rester regroupées en tête de programme
            if (!isDeclarationPlacementValid(action, declarationPhase)) {
                return false;
            }
            if (action.getType() != Type.VAR_DECLARATION) {
                declarationPhase = false;
            }

            // Si une action a déjà une valeur invalide, le programme est invalide
            if (!action.isValidValueProperty().get()) {
                return false;
            }

            // On vérifie que la suite PEN_UP / PEN_DOWN reste cohérente
            if (!isPenSequenceValid(action, penIsDown)) {
                return false;
            }
            penIsDown = updatePenState(action, penIsDown);

            if (action.opensRepeatBlock()) {
                // On retrouve la fin du bloc
                int endIndex = findMatchingEndRepeat(index);
                if (endIndex == -1) {
                    return false;
                }

                // Si le repeat est piloté par une variable, cette variable ne peut pas être modifiée dans le bloc
                String loopVariableName = getLoopVariableName(action);
                if (loopVariableName != null && isLoopCounterModified(loopVariableName, index, endIndex)) {
                    return false;
                }

                loopDepth++;
            } else if (action.closesRepeatBlock()) {
                // Un END_REPEAT sans ouverture correspondante rend la structure invalide
                loopDepth--;
                if (loopDepth < 0) {
                    return false;
                }
            }
        }

        // S'il reste des repeats ouverts, le programme est incomplet
        return loopDepth == 0;
    }

    /**
     * Les déclarations sont autorisées uniquement tant qu'aucune autre action n'a été rencontrée.
     */
    private boolean isDeclarationPlacementValid(Action action, boolean declarationPhase) {
        return action.getType() != Type.VAR_DECLARATION || declarationPhase;
    }

    /**
     * Simule l'état du stylo pour repérer les PEN_UP / PEN_DOWN impossibles.
     */
    private boolean isPenSequenceValid(Action action, boolean penIsDown) {
        if (action.getType() == Type.PEN_UP) {
            return penIsDown;
        }
        if (action.getType() == Type.PEN_DOWN) {
            return !penIsDown;
        }
        return true;
    }

    /**
     * Met à jour l'état simulé du stylo après validation de l'action.
     */
    private boolean updatePenState(Action action, boolean penIsDown) {
        if (action.getType() == Type.PEN_UP) {
            return false;
        }
        if (action.getType() == Type.PEN_DOWN) {
            return true;
        }
        return penIsDown;
    }

    /**
     * Retrouve le END_REPEAT associé en tenant compte des repeats imbriqués.
     */
    private int findMatchingEndRepeat(int startIndex) {
        int depth = 0;

        for (int i = startIndex; i < choosenActions.size(); i++) {
            Action action = choosenActions.get(i);

            if (action.opensRepeatBlock()) {
                depth++;
            } else if (action.closesRepeatBlock()) {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }

        return -1;
    }

    /**
     * Renvoie le nom de la variable utilisée comme compteur du repeat.
     * Si le repeat utilise un littéral, on renvoie null.
     */
    private String getLoopVariableName(Action action) {
        if (action.valueProperty() == null) {
            return null;
        }

        VariableOrLitteral value = action.valueProperty().get();
        if (value == null) {
            return null;
        }

        if (value.nameProperty() == null) {
            return null;
        }

        return value.nameProperty().get();
    }

    /**
     * Vérifie si la variable compteur d'un repeat est modifiée dans son bloc,
     * soit par assignation, soit par incrémentation.
     */
    private boolean isLoopCounterModified(String varName, int startIndex, int endIndex) {
        for (int i = startIndex + 1; i < endIndex; i++) {
            Action action = choosenActions.get(i);

            if (modifiesVariable(action, varName)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Une action modifie une variable si elle la cible explicitement
     * via une assignation ou une incrémentation.
     */
    private boolean modifiesVariable(Action action, String varName) {
        String targetName = action.getTargetVariableName();

        if (targetName == null || !targetName.equals(varName)) {
            return false;
        }

        return action.getType() == Type.VAR_ASSIGNMENT
                || action.getType() == Type.INCREMENT_VARIABLE;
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

    // On ajoute un paramètre 'insertionIndex'
    public void addAction(int catalogIndex, int insertionIndex) {
        Action action = Catalog.getAction(catalogIndex);
        if (action != null) {
            Action copy = action.copy();

            // On utilise l'index envoyé par le ViewModel (la sélection UI)
            int insertPos = insertionIndex + 1;

            if (insertPos >= 0 && insertPos <= choosenActions.size()) {
                choosenActions.add(insertPos, copy);
            } else {
                choosenActions.add(copy);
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
        if (index >= 0 && index < choosenActions.size() - 1) {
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

    public void loadActions() {
        currentIndex.set(-1);
        changedWhileExecuting.set(false);
        variables.clear();
        memoryVariables.clear();

        // 1. On associe les "Répéter" avec leurs "Fin Répéter" par leurs index !
        java.util.Stack<Integer> stack = new java.util.Stack<>();
        for (int i = 0; i < choosenActions.size(); i++) {
            Action action = choosenActions.get(i);
            // Réinitialisation de sécurité
            action.setMatchingIndex(-1);

            if (action.opensRepeatBlock()) {
                stack.push(i);
            } else if (action.closesRepeatBlock()) {
                if (!stack.isEmpty()) {
                    int startIdx = stack.pop();
                    choosenActions.get(startIdx).setMatchingIndex(i); // Repeat connait son End
                    action.setMatchingIndex(startIdx); // End connait son Repeat
                }
            }
        }

        // 2. On distribue la mémoire
        for (Action action : choosenActions) {
            action.linkToMemory(variables);
        }

        currentIndex.set(0);
    }

    public void next() {
        if (currentIndex.get() >= 0 && currentIndex.get() < choosenActions.size()) {
            Action action = choosenActions.get(currentIndex.get());

            // On exécute l'action (Pour Repeat, ça reset juste son compteur)
            action.execute();

            // On ajoute la variable à l'interface SI c'est une déclaration
            if (action.getType() == Type.VAR_DECLARATION) {
                Variable var = (Variable) action.valueProperty().get();

                // On vérifie qu'elle n'est pas déjà dans la liste (sécurité)
                if (!memoryVariables.contains(var)) {
                    memoryVariables.add(var);
                }
            }

            // Par défaut, on passe à la ligne suivante
            int nextIndex = currentIndex.get() + 1;

            // LOGIQUE DE SAUT (Jump)
            if (action.opensRepeatBlock()) {
                // Si la valeur est <= 0, on zappe toute la boucle
                if (!action.shouldEnterLoop()) {
                    int endIndex = action.getMatchingIndex();
                    if (endIndex != -1) {
                        nextIndex = endIndex + 1; // On saute au-delà du EndRepeat
                    }
                }
            } else if (action.closesRepeatBlock()) {
                // On est à la fin ! Faut-il remonter ?
                int startIndex = action.getMatchingIndex();
                if (startIndex != -1) {
                    Action repeatAction = choosenActions.get(startIndex);
                    if (repeatAction.shouldRepeat()) {
                        nextIndex = startIndex + 1; // BOOM ! Le curseur remonte !
                    }
                }
            }

            currentIndex.set(nextIndex);
        }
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
                // Si l'action n'a pas de cible, la méthode est ignorée !
                copy.setTargetVariableName(parts[1].trim());
                copy.setValue(parseValue(parts[2].trim()));
            } else if (parts.length == 2) {
                if (type == Type.VAR_DECLARATION) {
                    // On charge le nom dans la Cible !
                    copy.setTargetVariableName(parts[1].trim());
                } else {
                    // Ex: MOVE_FORWARD;30
                    copy.setValue(parseValue(parts[1].trim()));
                }
            }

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
            return type.name() + ";";
        }
        // 2. Actions à DEUX paramètres (Cible et Valeur)
        else if (type == Type.VAR_ASSIGNMENT || type == Type.INCREMENT_VARIABLE) {
            VariableOrLitteral value = action.valueProperty().get();
            return type.name() + ";" + action.getTargetVariableName() + ";" + (value != null ? value.getName() : "");
        }
        // 3. VarDeclaration utilise sa Cible (Target) !
        else if (type == Type.VAR_DECLARATION) {
            return type.name() + ";" + action.getTargetVariableName();
        }
        // 4. Actions à UN paramètre (Avancer, Tourner, Repeat)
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
        // Met à jour la cible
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
