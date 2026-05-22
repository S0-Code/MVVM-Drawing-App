package scratch.view;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import scratch.model.*;
import scratch.viewmodel.MainViewModel;
import javafx.scene.control.CheckBox;

public class CatalogView extends VBox {
    private final ListView<Action> catalog = new ListView<>();
    private final Label catalogTitle = new Label("Palette d'actions");
    private final Button addButton = new Button("Ajouter au programme");
    private final CheckBox advancedModeCheck = new CheckBox("Mode avancé (Rectangle)");

    private final MainViewModel mainViewModel;

    public CatalogView(MainViewModel mainViewModel) {
        super(10);
        this.mainViewModel = mainViewModel;

        this.setPadding(new Insets(16, 16, 12, 16));

        mainViewModel.advancedForRectangleProperty().bind(advancedModeCheck.selectedProperty());
        // Configuration des données
        catalog.setItems(mainViewModel.getCatalogActions());
        // Pour afficher les nom des actions sans leur valeur
        // On passe 'false' car la liste n'affiche que le nom de l'action
        catalog.setCellFactory(lv -> new ActionCell(false));

        // Configuration des actions
        addButton.setOnAction(e -> mainViewModel.addAction());
        this.catalog.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                mainViewModel.addAction();
            }
        });

        // Configuration du disable
        addButton.disableProperty().bind(mainViewModel.canAdd().not());

        // Configuration de la sélection
        this.catalog.getSelectionModel().selectedIndexProperty()
                .addListener((observable, oldValue, newValue) -> {
                    this.mainViewModel.catalogIndexProperty().setValue(newValue.intValue());
                });

        this.getChildren().addAll(catalogTitle, catalog, addButton, advancedModeCheck);
    }
}