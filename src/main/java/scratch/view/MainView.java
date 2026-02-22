package scratch.view;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import scratch.model.Action;
import scratch.viewmodel.MainViewModel;

public class MainView extends BorderPane {

    private final MainViewModel mainViewModel;

    private final ListView<Action> catalog = new ListView<>(),
            choosenActions = new ListView<>();

    private final Button addButton = new Button("Ajouter au programme"),
            duplicateButton = new Button("Dupliquer"),
            removeButton = new Button("Supprimer"),
            upButton = new Button("Monter"), downButton = new Button("Descendre"),
            clearButton = new Button("Vider tout"),
            loadButton = new Button("Charger"),
            nextButton = new Button("Suivant");

    private final Label catalogTitle =
            new Label("Palette d'actions"),
            choosenActionsTitle = new Label("Programme"),
            sheetTitle = new Label("Scène");

    private final VBox catalogBox = new VBox(10), choosenActionsBox = new VBox(10), sheetBox = new VBox(10);

    private final HBox buttonBoxMiddle = new HBox(10);
    private final HBox buttonBoxRight = new HBox(10);


    public MainView(MainViewModel mainViewModel) {
        this.mainViewModel = mainViewModel;
        configLeft();
        configMiddle();
        configRight();
        this.setLeft(catalogBox);
        this.setCenter(addButton);
        this.setRight(choosenActionsBox);
        loadData();
        configActions();
        configButtonsDisabling();
        configSelectionModels();
        beautify();
    }


    private void configLeft() {
        catalogBox.getChildren().addAll(catalogTitle, catalog, addButton);
    }

    private void configMiddle() {
        configButtonsMiddle();
        choosenActionsBox.getChildren().addAll(choosenActionsTitle, choosenActions, buttonBoxMiddle);
    }

    private void configRight() {
        configButtonsRight();
        sheetBox.getChildren().addAll(sheetTitle, buttonBoxRight);
    }

    private void configButtonsMiddle() {
        buttonBoxMiddle.getChildren().addAll(upButton, downButton, duplicateButton, removeButton, clearButton);
    }

    private void configButtonsRight() {
        buttonBoxMiddle.getChildren().addAll(loadButton, nextButton);
    }

    private void loadData() {
        catalog.setItems(mainViewModel.getCatalogActions());
        choosenActions.setItems(mainViewModel.getChoosenActions());
    }

    private void configActions() {
        addButton.setOnAction(e -> mainViewModel.addAction());
        removeButton.setOnAction(e -> mainViewModel.removeAction());
        upButton.setOnAction(e -> mainViewModel.upAction());
        downButton.setOnAction(e -> mainViewModel.downAction());
        clearButton.setOnAction(e -> mainViewModel.clearActions());
        duplicateButton.setOnAction(e -> mainViewModel.duplicateAction());
        loadButton.setOnAction(e -> mainViewModel.loadActions());
        this.catalog.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                mainViewModel.addAction();
            }
        });
    }

    private void configButtonsDisabling() {
        removeButton.disableProperty().bind(mainViewModel.canRemove().not());
        upButton.disableProperty().bind(mainViewModel.canUp().not());
        downButton.disableProperty().bind(mainViewModel.canDown().not());
        addButton.disableProperty().bind(mainViewModel.canAdd().not());
        loadButton.disableProperty().bind(mainViewModel.canLoad().not());
    }

    private void configSelectionModels() {
        this.catalog.getSelectionModel().selectedIndexProperty()
                .addListener((observable, oldValue, newValue) -> {
                    this.mainViewModel.catalogIndexProperty().setValue(newValue.intValue());
                });
        this.choosenActions.getSelectionModel().selectedIndexProperty().addListener((observable, oldValue, newValue) -> {
            this.mainViewModel.choosenIndexProperty().setValue(newValue.intValue());
        });
        this.mainViewModel.choosenIndexProperty().addListener((observable, oldValue, newValue) -> {
            this.choosenActions.getSelectionModel().select(newValue.intValue());
        });
    }

    private void beautify() {
        this.catalog.setPadding(new Insets(16, 16, 12, 16));
        this.choosenActions.setPadding(new Insets(16, 16, 12, 16));
        this.catalogBox.setPadding(new Insets(16, 16, 12, 16));
        this.choosenActionsBox.setPadding(new Insets(16, 16, 12, 16));
    }


}
