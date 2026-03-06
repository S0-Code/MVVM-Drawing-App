package scratch.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Program {
    private IntegerProperty currentIndex = new SimpleIntegerProperty(-1);

    private ObservableList<Action> choosenActions = FXCollections.observableArrayList();

    public ObservableList<Action> getchoosenActions() {
        return FXCollections.unmodifiableObservableList(choosenActions);
    }

    public void addAction(int index) {
        Action action = Catalog.getAction(index);
        if (action != null) {
            choosenActions.add(action);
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
        choosenActions.add(action);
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
        if (currentIndex.get() < choosenActions.size()){
            Action action = choosenActions.get(currentIndex.get());
            action.execute();
            currentIndex.set(currentIndex.get() +1);
        }

    }

    public void loadActionsOrReset() {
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

    public void addActionFromString(String line) {
        String[] parts = line.trim().split(";");
        Type type = Type.valueOf(parts[0]);

//        switch (type) {
//            case PEN_UP -> choosenActions.add(new PenUpAction())
//        }

    }
}
