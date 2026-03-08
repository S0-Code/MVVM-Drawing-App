package scratch.view;


import javafx.beans.InvalidationListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.stage.FileChooser;
import scratch.model.*;
import scratch.viewmodel.MainViewModel;

import java.io.File;

public class MainView extends BorderPane {
    private final int PEN_HEAD_SIZE = 2;
    private final int PEN_SIZE = 15;
    private final MainViewModel mainViewModel;


    private final ListView<Action> catalog = new ListView<>(),
            choosenActions = new ListView<>();
    private final Polygon pen = new Polygon();
    private final Circle headPen = new Circle(PEN_HEAD_SIZE);

    private final MenuBar menuBar = new MenuBar();
    private final Menu fileMenu = new Menu("File");
    private final MenuItem saveItem = new MenuItem("Save");
    private final MenuItem openItem = new MenuItem("Open");
    FileChooser fileChooser = new FileChooser();


    private final Button addButton = new Button("Ajouter au programme"),
            duplicateButton = new Button("Dupliquer"),
            removeButton = new Button("Supprimer"),
            upButton = new Button("Monter"), downButton = new Button("Descendre"),
            clearButton = new Button("Vider tout"),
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
    private final Pane overlay = new Pane();
    private final StackPane canvasContainer = new StackPane(canvas, overlay);


    private final HBox buttonBoxMiddle = new HBox(10);
    private final HBox buttonBoxRight = new HBox(10);


    public MainView(MainViewModel mainViewModel) {
        this.mainViewModel = mainViewModel;
        configTop();
        configLeft();
        configMiddle();
        configRight();
        this.setTop(menuBar);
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



    private void configTop() {
        menuBar.getMenus().add(fileMenu);
        fileMenu.getItems().addAll(openItem, saveItem);
        fileChooser.setTitle("Scratch Program");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Scratch Files", "*.scr")
        );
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
        sheetBox.getChildren().addAll(sheetTitle, canvasContainer, buttonBoxRight);
        overlay.getChildren().addAll(pen, headPen);
        // overlay ne doit pas relayout ses enfants
        pen.setManaged(false);
        headPen.setManaged(false);
        // et overlay doit prendre la taille du canvas
        overlay.setPickOnBounds(false);
        overlay.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        overlay.setPrefSize(canvas.getWidth(), canvas.getHeight());
        overlay.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        redraw(); // initialise le dessin
        drawGrid();

        mainViewModel.getLines().addListener((InvalidationListener)  change -> {
            System.out.println("la vue a capté un changement dans les lignes");
            redraw();
        });

        mainViewModel.penPositionProperty().addListener((obs, oldP, newP) -> redraw());

        mainViewModel.penAngleProperty().addListener((obs, oldA, newA) -> redraw());
    }

    private void redraw() {
        System.out.println("j'ai redessiné la grid");
        drawGrid();
    }

    private void drawGrid() {
        System.out.println("j'ai dessiné la grid");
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
        System.out.println("x : " + mainViewModel.penPositionProperty().get().getX());
        System.out.println("y : " + mainViewModel.penPositionProperty().get().getY());
        // Optionnel : Dessiner le curseur (le petit triangle bleu au centre)
        drawCursor(
                gc,
                mainViewModel.penPositionProperty().get().getX(),
                mainViewModel.penPositionProperty().get().getY(),
                mainViewModel.penAngleProperty().get()
                );
        drawLines(gc);
    }

    private void drawLines(GraphicsContext gc) {
        for (Line line : mainViewModel.getLines()){
            double[] coordinates = line.getCoordinates();
            gc.setStroke(Color.RED);
            gc.setLineWidth(2);

            gc.strokeLine(coordinates[0], coordinates[1], coordinates[2], coordinates[3]);
        }
    }



    private void drawCursor(GraphicsContext gc, double x, double y, double angle) {
        // angle on degrees
        double xP1 = x + PEN_SIZE * Math.sin(Math.toRadians(60)) * Math.cos(Math.toRadians(angle + 90)),
                yP1 = y - PEN_SIZE * Math.sin(Math.toRadians(60)) * Math.sin(Math.toRadians(angle + 90)),
                xP2 = x - PEN_SIZE * Math.sin(Math.toRadians(30)) * Math.cos(Math.toRadians(angle)),
                yP2 = y + PEN_SIZE * Math.sin(Math.toRadians(30)) * Math.sin(Math.toRadians(angle)),
                xP3 = x + PEN_SIZE * Math.sin(Math.toRadians(30)) * Math.cos(Math.toRadians(angle)),
                yP3 = y - PEN_SIZE * Math.sin(Math.toRadians(30)) * Math.sin(Math.toRadians(angle));

        this.pen.getPoints().setAll(xP1, yP1, xP2, yP2, xP3, yP3); // draw the body (triangle)
        this.pen.setFill(Color.DEEPSKYBLUE); // Color of the body
        this.pen.setStroke(Color.BLACK);
        this.headPen.setCenterX(xP1); // move the head of the turtle (circle)
        this.headPen.setCenterY(yP1);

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


        catalog.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Action item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.displayName());
                if (item instanceof MoveForwardAction)
                    setTextFill(Color.BLUE);
                else if (item instanceof AbstractActionTurn)
                    setTextFill(Color.RED);
                else if (item instanceof AbstractActionWithoutParameter)
                    setTextFill(Color.GREEN);
            }
        });

        choosenActions.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Action item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.displayWithValue());
                if (item instanceof MoveForwardAction)
                    setTextFill(Color.BLUE);
                else if (item instanceof AbstractActionTurn)
                    setTextFill(Color.RED);
                else if (item instanceof AbstractActionWithoutParameter)
                    setTextFill(Color.GREEN);
            }
        });
    }

    private void configActions() {
        addButton.setOnAction(e -> mainViewModel.addAction());
        removeButton.setOnAction(e -> mainViewModel.removeAction());
        upButton.setOnAction(e -> mainViewModel.upAction());
        downButton.setOnAction(e -> mainViewModel.downAction());
        clearButton.setOnAction(e -> mainViewModel.clearActions());
        duplicateButton.setOnAction(e -> mainViewModel.duplicateAction());;
        sheetButton1.setOnAction(e->mainViewModel.loadActionsOrReset());
        sheetButton2.setOnAction(e->mainViewModel.execute());
        openItem.setOnAction(e-> {
            File file = selectFile();
            if (file != null){
                mainViewModel.openProgram(file);
            }
        });
        saveItem.setOnAction(e -> {
            File file = selectSaveFile();
            if (file != null) {
                mainViewModel.saveProgram(file);
            }
        });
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
        this.mainViewModel.getCurrentIndexProperty().addListener((observable, oldValue, newValue) -> {
            this.choosenActions.getSelectionModel().select(newValue.intValue());
        });
        this.choosenActions.getSelectionModel().selectedItemProperty().addListener((obs, oldAction, newAction) -> {
            updateDetailPane(newAction);
        });
    }

    private File selectFile() {
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            System.out.println("Fichier choisi : " + file.getAbsolutePath());
        }
        return file;
    }

    private File selectSaveFile() {
        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            System.out.println("Fichier à enregistrer : " + file.getAbsolutePath());
        }
        return file;
    }


    private void updateDetailPane(Action selectedAction) {
        if (selectedAction == null) {
            detailPane.setContent(new Label("(aucune action sélectionnée)"));
            return;
        }
        VBox layout = new VBox(5);
        HBox detailContent = new HBox(10);
        detailContent.setAlignment(Pos.CENTER_LEFT);

        TextField valueField = new TextField();
        valueField.setPrefWidth(60); // Un peu plus large pour le confort
        Label unitLabel = new Label();
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);

        if (selectedAction instanceof MoveForwardAction move) {
            detailContent.getChildren().add(new Label("Avancer de "));
            valueField.setText(String.valueOf(move.getDistance()));
            unitLabel.setText(" pixels");

            valueField.textProperty().addListener((obs, oldVal, newVal) -> {
                String input = newVal.trim();
                if (input.isEmpty()) {
                    errorLabel.setText("La valeur ne peut pas être vide");
                    return;
                }
                try {
                    int val = Integer.parseInt(input);
                    if (val > 0 && val <= 100) {
                        mainViewModel.updateSelectedActionValue(val);
                        errorLabel.setText("");
                        choosenActions.refresh(); // Mise à jour immédiate du texte dans la liste
                    } else {
                        errorLabel.setText("La valeur doit être entre 1 et 100");
                    }
                } catch (NumberFormatException e) {
                    errorLabel.setText("Erreur : nombre entier attendu");
                }
            });
        }
        else if (selectedAction instanceof AbstractActionTurn turn) {
            String dir = (selectedAction instanceof TurnLeftAction) ? "gauche" : "droite";
            detailContent.getChildren().add(new Label("Angle vers la " + dir + " "));
            valueField.setText(String.valueOf(turn.getAngle()));
            unitLabel.setText(" degrés");

            valueField.textProperty().addListener((obs, oldVal, newVal) -> {
                String input = newVal.trim();
                if (input.isEmpty()) {
                    errorLabel.setText("L'angle ne peut pas être vide");
                    return;
                }
                try {
                    int val = Integer.parseInt(input);
                    if (val >= 1 && val <= 180) {
                        mainViewModel.updateSelectedActionValue(val);
                        errorLabel.setText("");
                        choosenActions.refresh();
                    } else {
                        errorLabel.setText("L'angle doit être compris entre 1° et 180°");
                    }
                } catch (NumberFormatException e) {
                    errorLabel.setText("Erreur : angle invalide");
                }
            });
        } else {
            // Pour PEN_UP / PEN_DOWN
            detailPane.setContent(new Label(selectedAction.displayName()));
            return;
        }

        detailContent.getChildren().addAll(valueField, unitLabel);
        layout.getChildren().addAll(detailContent, errorLabel);
        detailPane.setContent(layout);
    }

    private void beautify() {
        Insets listPadding = new Insets(16, 16, 12, 16);
        this.catalog.setPadding(listPadding);
        this.choosenActions.setPadding(listPadding);
        this.catalogBox.setPadding(listPadding);
        this.choosenActionsBox.setPadding(listPadding);

        this.sheetBox.setSpacing(15);
        this.sheetBox.setPadding(new Insets(10));
        this.sheetBox.setAlignment(Pos.TOP_CENTER);

        this.detailPane.setCollapsible(false);
        this.detailPane.setPrefHeight(130); // Espace suffisant pour le TextField + Message d'erreur

        this.canvasContainer.setStyle("-fx-border-color: #bdbdbd; -fx-background-color: white;");
        // Synchronisation parfaite avec la taille du canvas
        this.canvasContainer.setPrefSize(canvas.getWidth(), canvas.getHeight());

        canvas.setLayoutX(0);
        canvas.setLayoutY(0);
    }


}
