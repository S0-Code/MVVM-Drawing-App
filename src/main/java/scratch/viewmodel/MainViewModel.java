package scratch.viewmodel;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.ObservableList;
import scratch.model.Action;
import scratch.model.Catalog;
import scratch.model.Program;
import scratch.model.Sheet;

public class MainViewModel {
    private final IntegerProperty choosenIndex = new SimpleIntegerProperty(-1),
            catalogIndex = new SimpleIntegerProperty(-1);

    private final Program choosenActions;
    private final Sheet sheet;

    public MainViewModel(Program choosenActions, Sheet sheet) {
        this.choosenActions = choosenActions;
        this.sheet = sheet;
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
        return Bindings.isEmpty(getChoosenActions()).not().and(choosenIndex.isEqualTo(-1));
    }

    public BooleanBinding canReset() {
        return choosenActions.currentIndexProperty().greaterThan(-1);
    }

    private int getChoosenIndex() {
        return choosenIndex.get();
    }

    public IntegerProperty choosenIndexProperty() {
        return choosenIndex;
    }

    public int getCatalogIndex() {
        return catalogIndex.get();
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
        }
    }

    public void loadActions(){
        if (choosenActions.nbChoosenActions() > 0) {
            choosenActions.loadActions();
        }
    }

    public void reset(){
        //efface le dessin et remet le programme sur la première action
        this.sheet.reset();
        this.choosenActions.loadActions();

    }

    public ObservableList<Action> getCatalogActions() {
        return Catalog.getActions();
    }

    public ObservableList<Action> getChoosenActions() {
        return choosenActions.getchoosenActions();
    }
}
