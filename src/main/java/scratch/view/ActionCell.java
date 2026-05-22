package scratch.view;

import javafx.geometry.Insets;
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
            // On réinitialise l'indentation pour les cellules vides
            setPadding(new Insets(5, 5, 5, 10));
        } else {
            // Logique de texte : nom seul ou nom + valeur
            setText(showValue ? item.displayWithValue() : item.displayName());

            // --- CALCUL DE L'INDENTATION VISUELLE (BOUCLES) ---
            int depth = 0;
            // On s'assure que la cellule est bien dans la liste et a un index
            if (getListView() != null && getIndex() >= 0) {
                // On regarde toutes les actions AVANT celle-ci pour compter la profondeur
                for (int i = 0; i < getIndex(); i++) {
                    Action prevAction = getListView().getItems().get(i);
                    if (prevAction.opensRepeatBlock()) {
                        depth++;
                    } else if (prevAction.closesRepeatBlock()) {
                        depth--;
                    }
                }

                // Si l'action actuelle est un "Fin répéter", on le recule d'un cran
                // pour qu'il soit parfaitement aligné avec son "Répéter" parent.
                if (item.closesRepeatBlock() && depth > 0) {
                    depth--;
                }
            }

            // On applique une marge à gauche : 20 pixels par niveau de profondeur
            setPadding(new Insets(5, 5, 5, 10 + (Math.max(0, depth) * 20)));

            // Logique de couleur
            if (item.getType().equals(Type.MOVE_FORWARD)) {
                setTextFill(Color.BLUE);
            } else if (item.getType().equals(Type.TURN_LEFT) || item.getType().equals(Type.TURN_RIGHT)) {
                setTextFill(Color.RED);
            } else if (item.getType().equals(Type.PEN_DOWN) || item.getType().equals(Type.PEN_UP)) {
                setTextFill(Color.GREEN);
            } else if (item.getType().equals(Type.DRAW_POLYGON)) {
                setTextFill(Color.GOLD);
            } else if (item.getType().equals(Type.DRAW_RECTANGLE)) {
                setTextFill(Color.PURPLE);
            } else {
                // S'applique aux Répéter, Fin Répéter, et Déclarations/Assignations
                setTextFill(Color.TURQUOISE);
            }
        }
    }
}