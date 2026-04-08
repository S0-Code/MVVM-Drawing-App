package scratch.view;

import javafx.beans.InvalidationListener;
import javafx.beans.binding.Bindings;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import scratch.model.Line;
import scratch.model.Variable;
import scratch.viewmodel.MainViewModel;

public class SheetView extends VBox {
    private final int PEN_HEAD_SIZE = 2;
    private final int PEN_SIZE = 15;
    private final MainViewModel mainViewModel;

    private final Polygon pen = new Polygon();
    private final Circle headPen = new Circle(PEN_HEAD_SIZE);

    private final Label sheetTitle = new Label("Scène");
    private final Canvas canvas = new Canvas(500, 500);
    private final Pane overlay = new Pane();
    private final StackPane canvasContainer = new StackPane(canvas, overlay);


    private final Label turtleInfoLabel = new Label();
    private final Label variablesTitle = new Label("Variables");
    private final TableView<Variable> variablesTable = new TableView<>();
    private final RadioButton autoExecRadio = new RadioButton("Exécution automatique");
    private final RadioButton manualExecRadio = new RadioButton("Exécution manuelle");
    private final ToggleGroup execModeGroup = new ToggleGroup();
    private final HBox radioBox = new HBox(10);

    private final Button sheetButton1 = new Button("Charger"),
            sheetButton2 = new Button("Exécuter");

    private final HBox buttonBoxRight = new HBox(10);

    public SheetView(MainViewModel mainViewModel) {
        super(10);
        this.mainViewModel = mainViewModel;

        configRight();
        configVariablesTable();
        configRadioButtons();
        configActions();
        configButtonsDisabling();
        configSheetButtonsText();
        configTurtleInfoBinding();
        beautify();
    }

    private void configRight() {
        configButtonsRight();

        this.getChildren().addAll(
                sheetTitle,
                canvasContainer,
                turtleInfoLabel,
                variablesTitle,
                variablesTable,
                radioBox,
                buttonBoxRight
        );

        overlay.getChildren().addAll(pen, headPen);

        // overlay ne doit pas relayout ses enfants
        pen.setManaged(false);
        headPen.setManaged(false);

        // et overlay doit prendre la taille du canvas
        overlay.setPickOnBounds(false);
        overlay.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        overlay.setPrefSize(canvas.getWidth(), canvas.getHeight());
        overlay.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        drawGrid();

        mainViewModel.getLines().addListener((InvalidationListener) change -> {
            drawGrid();
        });

        mainViewModel.penPositionProperty().addListener((obs, oldP, newP) -> drawGrid());
        mainViewModel.penAngleProperty().addListener((obs, oldA, newA) -> drawGrid());
    }

    // Ajoute cet attribut en haut
    private final Slider speedSlider = new Slider(1, 10, 5);

    private void configVariablesTable() {
        // On type les colonnes avec 'Variable' !
        TableColumn<Variable, String> nameCol = new TableColumn<>("Nom");
        nameCol.setCellValueFactory(data -> data.getValue().nameProperty());

        TableColumn<Variable, Number> valCol = new TableColumn<>("Valeur");
        valCol.setCellValueFactory(data -> data.getValue().valueProperty());

        nameCol.prefWidthProperty().bind(variablesTable.widthProperty().divide(2).subtract(1));
        valCol.prefWidthProperty().bind(variablesTable.widthProperty().divide(2).subtract(1));

        variablesTable.setPlaceholder(new Label("Aucun contenu dans la table"));
        variablesTable.getColumns().setAll(nameCol, valCol);
        variablesTable.setPrefHeight(120);

        // On lie le tableau à la mémoire !
        variablesTable.setItems((ObservableList) mainViewModel.getMemoryVariables());
    }

    private void configRadioButtons() {
        autoExecRadio.setToggleGroup(execModeGroup);
        manualExecRadio.setToggleGroup(execModeGroup);
        manualExecRadio.setSelected(true);

        //On lie la visibilité du slider au bouton "Automatique"
        speedSlider.visibleProperty().bind(autoExecRadio.selectedProperty());
        speedSlider.managedProperty().bind(speedSlider.visibleProperty());

        radioBox.getChildren().addAll(autoExecRadio, manualExecRadio, speedSlider);
        radioBox.setAlignment(Pos.CENTER);
    }


    private void configTurtleInfoBinding() {
        // Met à jour le texte dynamiquement quand la tortue bouge ou tourne
        turtleInfoLabel.textProperty().bind(Bindings.createStringBinding(() ->
                        String.format("Tortue : x = %.1f, y = %.1f, direction = %.1f °",
                                mainViewModel.getXPositionProperty().get(),
                                mainViewModel.getYPositionProperty().get(),
                                mainViewModel.penAngleProperty().get()),
                mainViewModel.penPositionProperty(), // On écoute le changement de Point
                mainViewModel.penAngleProperty()     // Et le changement d'angle
        ));
    }

    private void drawGrid() {
        var gc = canvas.getGraphicsContext2D();
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        double step = 50; // Taille d'un carreau

        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, width, height);

        gc.setStroke(Color.rgb(230, 230, 230));
        gc.setLineWidth(1.0);

        for (double x = 0; x <= width; x += step) {
            gc.strokeLine(x, 0, x, height);
        }
        for (double y = 0; y <= height; y += step) {
            gc.strokeLine(0, y, width, y);
        }

        drawCursor(
                mainViewModel.getXPositionProperty().get(),
                mainViewModel.getYPositionProperty().get(),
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

    private void drawCursor(double x, double y, double angle) {
        double xP1 = x + PEN_SIZE * Math.sin(Math.toRadians(60)) * Math.cos(Math.toRadians(angle + 90)),
                yP1 = y - PEN_SIZE * Math.sin(Math.toRadians(60)) * Math.sin(Math.toRadians(angle + 90)),
                xP2 = x - PEN_SIZE * Math.sin(Math.toRadians(30)) * Math.cos(Math.toRadians(angle)),
                yP2 = y + PEN_SIZE * Math.sin(Math.toRadians(30)) * Math.sin(Math.toRadians(angle)),
                xP3 = x + PEN_SIZE * Math.sin(Math.toRadians(30)) * Math.cos(Math.toRadians(angle)),
                yP3 = y - PEN_SIZE * Math.sin(Math.toRadians(30)) * Math.sin(Math.toRadians(angle));

        this.pen.getPoints().setAll(xP1, yP1, xP2, yP2, xP3, yP3);
        this.pen.setFill(Color.DEEPSKYBLUE);
        this.pen.setStroke(Color.BLACK);
        this.headPen.setCenterX(xP1);
        this.headPen.setCenterY(yP1);
    }

    private void configButtonsRight() {
        buttonBoxRight.getChildren().addAll(sheetButton1, sheetButton2);
        buttonBoxRight.setAlignment(Pos.CENTER);
        buttonBoxRight.setSpacing(10);
    }

    private void configActions() {
        sheetButton1.setOnAction(e -> mainViewModel.loadActionsOrReset());
        sheetButton2.setOnAction(e -> mainViewModel.execute());

        // TODO: Ajouter des écouteurs sur les radio boutons si le ViewModel doit savoir
        // quel mode d'exécution est sélectionné (Automatique ou Manuel).
    }

    private void configButtonsDisabling() {
        sheetButton1.disableProperty().bind(mainViewModel.canLoad().not());
        sheetButton2.disableProperty().bind(mainViewModel.canExecute().not());
    }

    private void configSheetButtonsText() {
        sheetButton1.textProperty().bind(mainViewModel.loadOrReset());
        sheetButton2.textProperty().bind(mainViewModel.executeOrNext());
    }

    private void beautify() {
        this.setSpacing(10);
        this.setPadding(new javafx.geometry.Insets(10));
        this.setAlignment(Pos.TOP_LEFT);

        this.canvasContainer.setStyle("-fx-border-color: #bdbdbd; -fx-background-color: white;");
        this.canvasContainer.setPrefSize(canvas.getWidth(), canvas.getHeight());
    }
}