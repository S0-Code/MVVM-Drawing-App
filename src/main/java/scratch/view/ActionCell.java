package scratch.view;

import javafx.scene.control.ListCell;
import javafx.scene.paint.Color;
import scratch.model.Action;
import scratch.model.Type;

public class ActionCell extends ListCell<Action> {
    private final boolean showValue;

    // Le constructeur permet de savoir si on affiche la valeur ou non
    public ActionCell(boolean showValue) {
        this.showValue = showValue;
    }

    @Override
    protected void updateItem(Action item, boolean empty) {
        super.updateItem(item, empty);

        if (empty || item == null) {
            setText(null);
            setGraphic(null);
        } else {
            // Logique de texte : nom seul ou nom + valeur
            setText(showValue ? item.displayWithValue() : item.displayName());

            // Logique de couleur
            if (item.getType().equals(Type.MOVE_FORWARD)) {
                setTextFill(Color.BLUE);
            } else if (item.getType().equals(Type.TURN_LEFT) || item.getType().equals(Type.TURN_RIGHT)) {
                setTextFill(Color.RED);
            } else if (item.getType().equals(Type.PEN_DOWN) || item.getType().equals(Type.PEN_UP)) {
                setTextFill(Color.GREEN);
            } else {
                setTextFill(Color.TURQUOISE);
            }
        }
    }
}