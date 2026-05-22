package scratch.viewmodel;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.*;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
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

    private final StringProperty advancedOrBasic = new SimpleStringProperty("Advanced mode");
    private final BooleanProperty advancedForPolygon = new SimpleBooleanProperty(false);
    private final BooleanProperty advancedForRectangle = new SimpleBooleanProperty(false);
    private final BooleanProperty showTeleportation = new SimpleBooleanProperty(false);


    private final FilteredList<Action> filteredCatalog;

    public MainViewModel(Program choosenActions, Sheet sheet) {
        this.choosenActions = choosenActions;
        this.sheet = sheet;

        // 1. Initialisation de la liste filtrée
        filteredCatalog = new FilteredList<>(Catalog.getActions());

        // 2. On écoute la CheckBox du Polygone et Rectangle !
        advancedForPolygon.addListener((obs, oldVal, isAdvanced) -> {
            updateCatalogFilter();
        });
        advancedForRectangle.addListener((obs, oldVal, isAdvanced) -> {
            updateCatalogFilter();
        });

        // 3. Par défaut, Mode Basic
        updateCatalogFilter();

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
        int filteredIdx = catalogIndex.get();

        Action selectedAction = getCatalogActions().get(filteredIdx);

        int realCatalogIndex = Catalog.getActions().indexOf(selectedAction);

        int insertPos = choosenIndex.get();
        if (insertPos == -1) {
            insertPos = choosenActions.getchoosenActions().size() - 1;
        }

        choosenActions.addAction(realCatalogIndex, insertPos);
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
            executeOrNext.set("Suivant");
            return;
        }

        int idx = choosenActions.currentIndexProperty().get();
        Action currentAction = choosenActions.getchoosenActions().get(idx);

        String runtimeError = currentAction.getRuntimeError(sheet);

        if (runtimeError != null) {
            hasRuntimeError.set(true);

            errorText.unbind();
            errorText.set(runtimeError);

            currentValueValid.unbind();
            currentValueValid.set(false);
            return;
        }

        choosenActions.execute();
    }

    public ObservableList<Action> getCatalogActions() {
        return filteredCatalog;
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


    private void updateCatalogFilter() {
        filteredCatalog.setPredicate(action -> {
            // Si c'est un Rectangle et que sa case n'est pas cochée -> caché
            if (action.getType() == Type.DRAW_RECTANGLE && !advancedForRectangle.get()) {
                return false;
            }
            // Si c'est un Polygone et que son menu n'est pas activé -> caché
            if (action.getType() == Type.DRAW_POLYGON && !advancedForPolygon.get()) {
                return false;
            }
            // Pour tout le reste, on affiche
            return true;
        });
    }

    // Le getter pour que la Vue puisse faire le .bind()
    public BooleanProperty advancedForRectangleProperty() {
        return advancedForRectangle;
    }

    public ReadOnlyStringProperty advancedOrBasicProperty() {
        return advancedOrBasic;
    }

    public void togglePolygonAdvancedMode() {
        // On inverse le booléen du polygone
        advancedForPolygon.set(!advancedForPolygon.get());

        // On met à jour le texte qui sera affiché dans le menu
        if (advancedForPolygon.get()) {
            advancedOrBasic.set("Basic mode");
        } else {
            advancedOrBasic.set("Advanced mode");
        }
    }

    public BooleanProperty showTeleportationProperty() {
        return showTeleportation;
    }

    public ObservableList<Line> getLinesDashes() {
        return sheet.getLinesDashes();
    }

    public void updateValue(int index, VariableOrLitteral newValue) {
        choosenActions.updateActionValue(index, newValue);
    }

    public void updateSecondaryValue(int index, VariableOrLitteral value) {
        choosenActions.updateActionSecondaryValue(index, value);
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
