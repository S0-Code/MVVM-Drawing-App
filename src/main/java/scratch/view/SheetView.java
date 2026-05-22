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
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class SheetView extends VBox {
    private final int PEN_HEAD_SIZE = 2;
    private final int PEN_SIZE = 15;
    private final MainViewModel mainViewModel;

    private final Polygon pen = new Polygon();
    private final Circle headPen = new Circle(PEN_HEAD_SIZE);

    private final Label sheetTitle = new Label("Scène");
    private final Canvas canvas = new Canvas(400, 400);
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

    CheckBox teleportCheck = new CheckBox("Afficher les téléportations");

    public SheetView(MainViewModel mainViewModel) {
        super(10);
        this.mainViewModel = mainViewModel;

        configRight();
        configVariablesTable();
        configTeleportation();
        configRadioButtons();
        configTimeline();
        configActions();
        configButtonsDisabling();
        configSheetButtonsText();
        configTurtleInfoBinding();
        beautify();
    }

    private void configRight() {
        configButtonsRight();

        // 1. CRÉATION DE L'ENCADRÉ
        VBox infoBox = new VBox(5, turtleInfoLabel, variablesTitle, variablesTable);
        infoBox.setStyle("-fx-border-color: lightgray; -fx-border-width: 1px; -fx-padding: 8px; -fx-background-color: #f8f8f8;");

        // --- LIGNES AJOUTÉES POUR SAUVER LES BOUTONS ---
        // On permet au tableau et à l'encadré de s'étirer s'il y a de la place,
        // ou de se compresser si la fenêtre est trop petite.
        VBox.setVgrow(infoBox, Priority.ALWAYS);
        VBox.setVgrow(variablesTable, Priority.ALWAYS);

        // 2. ORDRE D'AJOUT DANS LA COLONNE PRINCIPALE
        this.getChildren().addAll(
                sheetTitle,
                canvasContainer,
                infoBox,          // L'encadré juste sous le canvas
                teleportCheck,
                radioBox,         // Les boutons radio
                buttonBoxRight,   // Les boutons Charger/Exécuter
                speedSlider       // Le slider tout en bas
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

        mainViewModel.getLinesDashes().addListener((InvalidationListener) change -> {
            drawGrid();
        });

        mainViewModel.penPositionProperty().addListener((obs, oldP, newP) -> drawGrid());
        mainViewModel.penAngleProperty().addListener((obs, oldA, newA) -> drawGrid());
    }


    private final Slider speedSlider = new Slider(0.01, 5, 3);
    private final Timeline autoExecTimeline = new Timeline();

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


        // 1. Force les colonnes à s'ajuster parfaitement

        variablesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);


        // 2. Force une hauteur minimale pour empêcher la VBox de l'écraser
        variablesTable.setMinHeight(50);

        variablesTable.setPrefHeight(120);


        variablesTable.setItems((ObservableList) mainViewModel.getMemoryVariables());


    }

    private void configTeleportation() {
        mainViewModel.showTeleportationProperty().bind(teleportCheck.selectedProperty());

        mainViewModel.showTeleportationProperty().addListener((obs, oldVal, newVal) -> {
            drawGrid();
        });
    }

    private void configRadioButtons() {
        autoExecRadio.setToggleGroup(execModeGroup);
        manualExecRadio.setToggleGroup(execModeGroup);
        manualExecRadio.setSelected(true);

        // On garde le binding de visibilité
        speedSlider.visibleProperty().bind(autoExecRadio.selectedProperty());
        speedSlider.managedProperty().bind(speedSlider.visibleProperty());

        // Style du slider (graduations)
        speedSlider.setShowTickLabels(true);
        speedSlider.setShowTickMarks(true);
        speedSlider.setMajorTickUnit(1);


        radioBox.getChildren().addAll(autoExecRadio, manualExecRadio);
        radioBox.setAlignment(Pos.CENTER);
    }

    private void configTimeline() {
        // La durée de base est de 1 seconde
        KeyFrame keyFrame = new KeyFrame(Duration.seconds(1), event -> {
            if (mainViewModel.canExecute().get()) {
                mainViewModel.execute();
            } else {
                autoExecTimeline.stop(); // S'arrête tout seul à la fin du programme
            }
        });

        autoExecTimeline.getKeyFrames().add(keyFrame);
        autoExecTimeline.setCycleCount(Animation.INDEFINITE);

        // On lie le rate à (1.0 / valeur_du_slider)
        // Bindings.divide() permet de créer cette relation mathématique dynamiquement
        autoExecTimeline.rateProperty().bind(
                Bindings.divide(1.0, speedSlider.valueProperty())
        );
    }


    private void configTurtleInfoBinding() {
        turtleInfoLabel.textProperty().bind(Bindings.createStringBinding(() -> {
                    double x = mainViewModel.getXPositionProperty().get() - canvas.getHeight()/2;;
                    double yRaw = mainViewModel.getYPositionProperty().get() - canvas.getWidth()/2;;
                    double y = (yRaw == 0) ? 0 : -yRaw;

                    double angle = mainViewModel.penAngleProperty().get();
                    double normalizedAngle = ((angle % 360) + 360) % 360;

                    return String.format("Tortue : x = %.1f, y = %.1f, direction = %.1f °",
                            x,
                            y,
                            normalizedAngle);
                },
                mainViewModel.penPositionProperty(),
                mainViewModel.penAngleProperty()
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

        for (Line line : mainViewModel.getLines()) {
            double[] coordinates = line.getCoordinates();
            gc.setStroke(Color.RED);
            gc.setLineWidth(2);
            gc.strokeLine(coordinates[0], coordinates[1], coordinates[2], coordinates[3]);
        }

        if (mainViewModel.showTeleportationProperty().get()) {
            gc.setStroke(Color.GRAY);
            gc.setLineDashes(10);
            for (Line dashLine : mainViewModel.getLinesDashes()) {
                double[] coordinates = dashLine.getCoordinates();
                gc.strokeLine(coordinates[0], coordinates[1], coordinates[2], coordinates[3]);
            }
            gc.setLineDashes(0);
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
        sheetButton1.setOnAction(e -> {
            autoExecTimeline.stop(); // Sécurité : on arrête tout si on recharge/réinitialise
            mainViewModel.loadActionsOrReset();
        });

        sheetButton2.setOnAction(e -> {
            if (autoExecRadio.isSelected()) {
                // Mode Automatique : Gérer Play / Pause
                if (autoExecTimeline.getStatus() == Animation.Status.RUNNING) {
                    autoExecTimeline.pause();
                } else {
                    if (mainViewModel.canExecute().get()) {
                        autoExecTimeline.play();
                    }
                }
            } else {
                // Mode Manuel : Comportement classique "pas à pas"
                mainViewModel.execute();
            }
        });

        // Sécurité : si on coche "Exécution manuelle" alors que ça tournait en auto, on stoppe
        execModeGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == manualExecRadio) {
                autoExecTimeline.stop();
            }
        });
    }

    private void configButtonsDisabling() {
        sheetButton1.disableProperty().bind(mainViewModel.canLoad().not());
        sheetButton2.disableProperty().bind(mainViewModel.canExecute().not());
    }

    private void configSheetButtonsText() {
        sheetButton1.textProperty().bind(mainViewModel.loadOrReset());

        // Le texte s'adapte au mode choisi ET à l'état de la Timeline
        sheetButton2.textProperty().bind(Bindings.createStringBinding(() -> {
                    if (autoExecRadio.isSelected()) {
                        return autoExecTimeline.getStatus() == Animation.Status.RUNNING ? "Pause" : "Play";
                    } else {
                        return mainViewModel.executeOrNext().get();
                    }
                },
                autoExecRadio.selectedProperty(),
                autoExecTimeline.statusProperty(),
                mainViewModel.executeOrNext()));
    }

    private void beautify() {
        this.setSpacing(10);

        // On met 30 pixels en bas pour bien aérer sous le slider
        this.setPadding(new javafx.geometry.Insets(10, 10, 30, 10));

        this.setAlignment(Pos.TOP_LEFT);

        this.canvasContainer.setStyle("-fx-border-color: #bdbdbd; -fx-background-color: white;");
        this.canvasContainer.setPrefSize(canvas.getWidth(), canvas.getHeight());
    }
}