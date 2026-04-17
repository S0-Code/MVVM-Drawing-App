package scratch.viewmodel;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.*;
import javafx.collections.ObservableList;
import scratch.model.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.stream.Stream;

public class MainViewModel {
    private final IntegerProperty choosenIndex = new SimpleIntegerProperty(-1),
            catalogIndex = new SimpleIntegerProperty(-1);
    private final StringProperty errorText = new SimpleStringProperty("");
    private final BooleanProperty currentValueValid = new SimpleBooleanProperty(true);
    private final BooleanProperty hasRuntimeError = new SimpleBooleanProperty(false);


    private final Program choosenActions;
    private final Sheet sheet;
    private final StringProperty loadOrReset = new SimpleStringProperty("Charger");
    private final StringProperty executeOrNext = new SimpleStringProperty("Exécuter");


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
        this.choosenIndex.addListener((obs, oldIndex, newIndex)->{
            errorText.unbind();
            currentValueValid.unbind();

            int index = newIndex.intValue();

            if (index < 0 || index >= choosenActions.getchoosenActions().size()) {
                errorText.set("");
                currentValueValid.set(true);
            } else {
                Action currentAction = choosenActions.getchoosenActions().get(newIndex.intValue());
                errorText.bind(currentAction.validationMessageProperty());
                currentValueValid.bind(currentAction.isValidValueProperty());
            }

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
        return Bindings.isEmpty(getChoosenActions()).not().and(choosenActions.isValidProgramProperty());
    }

    public BooleanBinding canClear() {
        return Bindings.isEmpty(getChoosenActions()).not();
    }

    public BooleanBinding canDuplicate(){
        return choosenIndex.greaterThanOrEqualTo(0);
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
                    return idx >= 0 && idx < size
                            && !choosenActions.changedWhileExecutingProperty().get()
                            && !hasRuntimeError.get();
                },
                choosenActions.currentIndexProperty(),
                choosenActions.getchoosenActions(),
                choosenActions.changedWhileExecutingProperty(),
                hasRuntimeError);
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

        hasRuntimeError.set(false);

        if (loadOrReset.get().equals("Réinitialiser") ){
            choosenActions.resetCurrentindex();
            executeOrNext.set("Exécuter");
            sheet.reset();
        }else {
            choosenActions.loadActions();
            sheet.reset();
        }

    }

    public void execute() {
        if (executeOrNext.get().equals("Exécuter")) {
            executeOrNext.setValue("Suivant");
        } else {
            int idx = choosenActions.currentIndexProperty().get();
            Action currentAction = choosenActions.getchoosenActions().get(idx);

            // On initialise un flag pour savoir si on doit bloquer l'action
            boolean isRuntimeError = false;

            // --- VÉRIFICATION RUNTIME ---
            if (currentAction.getType() == Type.MOVE_FORWARD) {
                VariableOrLitteral valueObj = currentAction.valueProperty().get();
                if (valueObj != null) {
                    int distance = valueObj.resolve();

                    if (distance > 100) {
                        isRuntimeError = true; // On lève le drapeau !
                        hasRuntimeError.set(true); // Bloque le moteur

                        // Force l'affichage du texte rouge dans ProgramView !
                        errorText.unbind();
                        errorText.set("Runtime Error");
                        currentValueValid.unbind();
                        currentValueValid.set(false);
                    }
                }
            }
            if (currentAction.getType() == Type.PEN_UP){
                if (!sheet.penIsDownProperty().get()){
                    isRuntimeError= true;
                    errorText.unbind();
                    errorText.set("Runtime Error");
                    currentValueValid.unbind();
                    currentValueValid.set(false);
                }


            }

            if (currentAction.getType() == Type.PEN_DOWN){
                if (sheet.penIsDownProperty().get()) {
                    isRuntimeError = true;
                    errorText.unbind();
                    errorText.set("Runtime Error");
                    currentValueValid.unbind();
                    currentValueValid.set(false);
                }

            }

            // On lance l'exécution de l'action UNIQUEMENT s'il n'y a pas d'erreur
            if (!isRuntimeError) {
                choosenActions.execute();
            }
        }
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

    public ReadOnlyDoubleProperty getXPositionProperty() {
        return sheet.penPositionProperty().get().getX();
    }

    public ReadOnlyDoubleProperty getYPositionProperty() {
        return sheet.penPositionProperty().get().getY();
    }

    public ReadOnlyDoubleProperty penAngleProperty() {
        return sheet.penAngleProperty();
    }

    public ReadOnlyIntegerProperty  getCurrentIndexProperty(){
        return choosenActions.currentIndexProperty();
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


    public void updateValue(int index, VariableOrLitteral newValue) {
        choosenActions.updateActionValue(index, newValue);
    }


    public ReadOnlyStringProperty errorTextProperty() {
        return errorText;
    }

    public ReadOnlyBooleanProperty currentValueValidProperty() {
        return currentValueValid;
    }

    public void updateVariableName(int index, String varName) {

        choosenActions.updateActionVariableName(index, varName);
    }


    public ObservableList<Variable> getMemoryVariables() {
        return choosenActions.getMemoryVariables();
    }

}
