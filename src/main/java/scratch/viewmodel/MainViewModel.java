package scratch.viewmodel;

import javafx.beans.InvalidationListener;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.*;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import scratch.model.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.stream.Stream;

public class MainViewModel {
    private final IntegerProperty choosenIndex = new SimpleIntegerProperty(-1),
            catalogIndex = new SimpleIntegerProperty(-1);

    private final Program choosenActions;
    private final Sheet sheet;
    private final StringProperty loadOrReset = new SimpleStringProperty("Charger");
    private final StringProperty executeOrNext = new SimpleStringProperty("Exécuter");

    private final StringProperty errorMessage = new SimpleStringProperty("");

    public StringProperty errorMessageProperty() { return errorMessage; }

    private final StringProperty actionLabelText = new SimpleStringProperty("");
    private final StringProperty unitLabelText = new SimpleStringProperty("");
    private final StringProperty currentActionValue = new SimpleStringProperty("");

    public StringProperty actionLabelTextProperty() {
        return actionLabelText;
    }

    public StringProperty unitLabelTextProperty() {
        return unitLabelText;
    }

    public StringProperty currentActionValueProperty() {
        return currentActionValue;
    }


    public MainViewModel(Program choosenActions, Sheet sheet) {
        this.choosenActions = choosenActions;
        this.sheet = sheet;
        addListeners();
    }


    private void addListeners() {
        choosenActions.currentIndexProperty().addListener((obs, oldVal, newVal)-> {
            if (newVal.intValue() == -1)
                loadOrReset.setValue("Charger");
            else {
                loadOrReset.setValue("Réinitialiser");
                if (newVal.intValue() == 0)
                    executeOrNext.setValue("Exécuter");
                else
                    executeOrNext.setValue("Suivant");
            }
        });

        choosenIndex.addListener((obs, oldIdx, newIdx) -> {
            errorMessage.set("");
            updateDetailTexts();
        });
    }

    public BooleanBinding canUp() {
        return choosenIndex.greaterThan(0);
    }

    public BooleanBinding canDown() {
        return Bindings.createBooleanBinding(() -> {
            int idx = getChoosenIndex();
            return idx >= 0 && idx < getChoosenActions().size() - 1;
        }, getChoosenActions(), choosenIndex);
    }

    public BooleanBinding canRemove() {
        return Bindings.isEmpty(getChoosenActions()).not()
                .and(choosenIndex.greaterThanOrEqualTo(0));
    }

    public BooleanBinding canAdd() {
        return catalogIndex.greaterThanOrEqualTo(0);
    }

    public BooleanBinding canLoad() {
        return Bindings.isEmpty(getChoosenActions()).not();
    }

    public ReadOnlyStringProperty loadOrReset() {
        return loadOrReset;
    }
    public ReadOnlyStringProperty executeOrNext() {
        return executeOrNext;
    }


    public BooleanBinding canExecute() {
        return Bindings.createBooleanBinding(() -> {
                    int idx = choosenActions.currentIndexProperty().get();
                    int size = choosenActions.getchoosenActions().size();
                    return idx >= 0 && idx < size;
                },
                choosenActions.currentIndexProperty(),
                choosenActions.getchoosenActions());
    }

    private int getChoosenIndex() {
        return choosenIndex.get();
    }

    public IntegerProperty choosenIndexProperty() {
        return choosenIndex;
    }


    public IntegerProperty catalogIndexProperty() {
        return catalogIndex;
    }

    public void addAction() {
        int idx = catalogIndex.get();
        choosenActions.addAction(idx);
    }

    public void upAction() {
        int idx = choosenIndex.get();
        if (idx > 0 && idx < choosenActions.nbChoosenActions()) {
            choosenActions.upAction(idx);
            choosenIndex.set(idx - 1);
        }
    }

    public void downAction() {
        int idx = choosenIndex.get();
        if (idx >= 0 && idx < choosenActions.nbChoosenActions() - 1) {
            choosenActions.downAction(idx);
            choosenIndex.set(idx + 1);
        }
    }

    public void removeAction() {
        int idx = choosenIndex.get();
        if (idx >= 0 && idx < choosenActions.nbChoosenActions()) {
            choosenActions.removeAction(idx);
        }
    }

    public void duplicateAction(){
        int idx = choosenIndex.get();
        if (idx >= 0 && idx < choosenActions.nbChoosenActions()) {
            choosenActions.duplicateAction(idx);
        }
    }

    public void clearActions(){
        if (choosenActions.nbChoosenActions() > 0) {
            choosenActions.clearActions();
            choosenActions.resetCurrentindex();
        }

    }

    public void loadActionsOrReset(){
        if (choosenActions.nbChoosenActions() > 0) {
            this.sheet.reset();
            choosenActions.loadActionsOrReset();
        }

    }

    public void execute(){
        choosenActions.execute();
    }

    public ObservableList<Action> getCatalogActions() {
        return Catalog.getActions();
    }

    public ObservableList<Action> getChoosenActions() {
        return choosenActions.getchoosenActions();
    }

    public ObservableList<Line> getLines() {
        return sheet.getLines();
    }

   public ReadOnlyObjectProperty<Point> penPositionProperty() {
        return sheet.penPositionProperty();
   }

    public ReadOnlyDoubleProperty penAngleProperty() {
        return sheet.penAngleProperty();
    }

    public ReadOnlyIntegerProperty  getCurrentIndexProperty(){
        return choosenActions.currentIndexProperty();
    }


    public void updateSelectedActionValue(int newValue) {
        int index = choosenIndex.get();
        ObservableList<Action> actions = getChoosenActions();

        if (index >= 0 && index < actions.size()) {
            Action selectedAction = actions.get(index);

            if (selectedAction instanceof MoveForwardAction move) {
                move.setDistance(newValue);
                move.setValue(newValue);
            } else if (selectedAction instanceof AbstractActionTurn turn) {
                turn.setAngle(newValue);
                turn.setValue(newValue);
            }

            this.sheet.reset();
            this.choosenActions.loadActionsOrReset();
        }
    }
    public void openProgram(File file) {
        clearActions();
        sheet.reset();
        try (Stream<String> lines = Files.lines(file.toPath())) {
            lines.forEach(line -> {
                choosenActions.addActionFromString(line);
            });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveProgram(File file) {
        try {
            Files.write(file.toPath(), choosenActions.toFileLines());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



    private void updateDetailTexts() {
        int index = choosenIndex.get();
        if (index < 0 || index >= getChoosenActions().size()) {
            actionLabelText.set("");
            unitLabelText.set("");
            currentActionValue.set("");
            return;
        }

        Action a = getChoosenActions().get(index);

        // On utilise getName() défini dans AbstractAction
        if (a instanceof MoveForwardAction move) {
            actionLabelText.set(move.getName()); // "Avancer de "
            unitLabelText.set(" pixels");
            currentActionValue.set(String.valueOf(move.getDistance()));
        } else if (a instanceof AbstractActionTurn turn) {
            actionLabelText.set(turn.getName()); // "Angle vers la ..."
            unitLabelText.set(" degrés");
            currentActionValue.set(String.valueOf(turn.getAngle()));
        } else {
            // Actions sans paramètres
            actionLabelText.set(a.displayName());
            unitLabelText.set("");
            currentActionValue.set("");
        }
    }

    public void updateValueFromUI(String input) {
        // 1. Récupérer l'action sélectionnée via l'index maintenu dans le ViewModel
        int index = choosenIndex.get();
        if (index < 0 || index >= getChoosenActions().size()) {
            return;
        }

        Action selectedAction = getChoosenActions().get(index);

        // 2. Validation du champ vide
        if (input == null || input.trim().isEmpty()) {
            errorMessage.set("La valeur ne peut pas être vide");
            return;
        }

        try {
            // 3. Tentative de conversion en nombre entier
            int val = Integer.parseInt(input.trim());

            // 4. Logique de validation métier selon le type d'action
            if (selectedAction instanceof MoveForwardAction) {
                if (val > 0 && val <= 100) {
                    updateSelectedActionValue(val);
                    errorMessage.set(""); // Efface l'erreur si valide
                } else {
                    errorMessage.set("La valeur doit être entre 1 et 100");
                }
            }
            else if (selectedAction instanceof AbstractActionTurn) {
                if (val >= 1 && val <= 180) {
                    updateSelectedActionValue(val);
                    errorMessage.set(""); // Efface l'erreur si valide
                } else {
                    errorMessage.set("L'angle doit être compris entre 1° et 180°");
                }
            }
        } catch (NumberFormatException e) {
            // Si l'utilisateur tape des lettres ou des symboles
            errorMessage.set("Erreur : nombre entier attendu");
        }
    }

}
