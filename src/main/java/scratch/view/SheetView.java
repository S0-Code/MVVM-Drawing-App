package scratch.view;

import javafx.beans.InvalidationListener;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import scratch.model.Line;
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

    private final Button sheetButton1 = new Button("Charger"),
            sheetButton2 = new Button("Exécuter");

    private final HBox buttonBoxRight = new HBox(10);

    public SheetView(MainViewModel mainViewModel) {
        super(10);
        this.mainViewModel = mainViewModel;

        configRight();
        configActions();
        configButtonsDisabling();
        configSheetButtonsText();
        beautify();
    }

    private void configRight() {
        configButtonsRight();
        this.getChildren().addAll(sheetTitle, canvasContainer, buttonBoxRight);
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
        this.setSpacing(15);
        this.setPadding(new javafx.geometry.Insets(10));
        this.setAlignment(Pos.TOP_CENTER);

        this.canvasContainer.setStyle("-fx-border-color: #bdbdbd; -fx-background-color: white;");
        this.canvasContainer.setPrefSize(canvas.getWidth(), canvas.getHeight());
    }
}