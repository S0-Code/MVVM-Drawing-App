package scratch.view;

import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.*;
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
//            loadButton = new Button("Charger"),
//            nextButton = new Button("Suivant"),
//            resetButton = new Button("Réinitialiser"),
//            executeButton = new Button("Exécuter")
            sheetButton1 = new Button("Charger"), // se transforme en Réinitialiser si index du programme > -1
            sheetButton2 = new Button("Exécuter"); // se transforme en suivant si index programme > 0

    private final Label catalogTitle =
            new Label("Palette d'actions"),
            choosenActionsTitle = new Label("Programme"),
            sheetTitle = new Label("Scène");

    private final TitledPane detailPane = new TitledPane();

    private final VBox catalogBox = new VBox(10), choosenActionsBox = new VBox(10);

    private final VBox sheetBox = new VBox(10);
    private final Canvas canvas = new Canvas(500, 500);

    private final HBox buttonBoxMiddle = new HBox(10);
    private final HBox buttonBoxRight = new HBox(10);


    public MainView(MainViewModel mainViewModel) {
        this.mainViewModel = mainViewModel;
        configLeft();
        configMiddle();
        configRight();
        this.setLeft(catalogBox);
        this.setCenter(choosenActionsBox);
        this.setRight(sheetBox);
        loadData();
        configActions();
        configButtonsDisabling();
        configSheetButtonsText();
        configSelectionModels();
        beautify();
    }




    private void configLeft() {
        catalogBox.getChildren().addAll(catalogTitle, catalog, addButton);
    }


    private void configMiddle() {
        configButtonsMiddle();

        detailPane.setText("Détail de l'action");

        Label defaultLabel = new Label("(aucune action sélectionnée)");
        detailPane.setContent(defaultLabel);

        choosenActionsBox.getChildren().addAll(
                choosenActionsTitle,
                choosenActions,
                buttonBoxMiddle,
                detailPane
        );


    }



    private void configRight() {
        configButtonsRight();

        StackPane canvasContainer = new StackPane(canvas);
        canvasContainer.setStyle("-fx-border-color: #bdbdbd; -fx-background-color: white;");
        canvasContainer.setPrefSize(100, 100);

        sheetBox.getChildren().addAll(sheetTitle, canvasContainer, buttonBoxRight);

        drawGrid();
    }

    private void drawGrid() {
        var gc = canvas.getGraphicsContext2D();
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        double step = 50; // Taille d'un carreau

        // Nettoyer le canvas (fond blanc)
        gc.setFill(javafx.scene.paint.Color.WHITE);
        gc.fillRect(0, 0, width, height);

        // Paramètres du trait pour la grille
        gc.setStroke(javafx.scene.paint.Color.rgb(230, 230, 230)); // Gris très clair
        gc.setLineWidth(1.0);

        // Dessiner les lignes verticales
        for (double x = 0; x <= width; x += step) {
            gc.strokeLine(x, 0, x, height);
        }

        // Dessiner les lignes horizontales
        for (double y = 0; y <= height; y += step) {
            gc.strokeLine(0, y, width, y);
        }

        // Optionnel : Dessiner le curseur (le petit triangle bleu au centre)
        drawCursor(gc, width / 2, height / 2);
    }



    private void drawCursor(javafx.scene.canvas.GraphicsContext gc, double x, double y) {
        gc.setFill(javafx.scene.paint.Color.DEEPSKYBLUE);
        gc.setStroke(javafx.scene.paint.Color.BLACK);

        // Dessin d'un petit triangle centré
        double[] xPoints = {x - 10, x + 10, x};
        double[] yPoints = {y + 10, y + 10, y - 10};

        gc.fillPolygon(xPoints, yPoints, 3);
        gc.strokePolygon(xPoints, yPoints, 3);
    }

    private void configButtonsMiddle() {
        buttonBoxMiddle.getChildren().addAll(upButton, downButton, duplicateButton, removeButton, clearButton);
    }

    private void configButtonsRight() {
//        buttonBoxRight.getChildren().addAll(loadButton, nextButton, resetButton, executeButton);
        buttonBoxRight.getChildren().addAll(sheetButton1, sheetButton2);
        buttonBoxRight.setAlignment(Pos.CENTER);
        buttonBoxRight.setSpacing(10);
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
//        loadButton.setOnAction(e -> mainViewModel.loadActions());
//        resetButton.setOnAction(e->mainViewModel.reset());
//        executeButton.setOnAction(e->mainViewModel.execute());
        sheetButton1.setOnAction(e->mainViewModel.loadActionsOrReset());
        sheetButton2.setOnAction(e->mainViewModel.execute());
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
//        loadButton.disableProperty().bind(mainViewModel.canLoad().not());
//        resetButton.disableProperty().bind(mainViewModel.canReset().not());
//        executeButton.disableProperty().bind(mainViewModel.canExecute().not());
        sheetButton1.disableProperty().bind(mainViewModel.canLoad().not());
        sheetButton2.disableProperty().bind(mainViewModel.canExecute().not());
    }

    private void configSheetButtonsText() {
        sheetButton1.textProperty().bind(mainViewModel.loadOrReset());
        sheetButton2.textProperty().bind(mainViewModel.executeOrNext());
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
        this.sheetBox.setSpacing(15);
        this.sheetBox.setPadding(new Insets(10));
        this.sheetBox.setAlignment(Pos.TOP_CENTER);
//        this.sheetBox.setPrefWidth(470);
        this.detailPane.setCollapsible(false);
        this.detailPane.setPrefHeight(100);
    }


}
