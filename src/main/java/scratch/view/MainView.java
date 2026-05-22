package scratch.view;

import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import scratch.viewmodel.MainViewModel;

import java.io.File;

public class MainView extends BorderPane {
    private final MainViewModel mainViewModel;
    private final MenuBar menuBar = new MenuBar();
    private final Menu fileMenu = new Menu("File");
    private final MenuItem saveItem = new MenuItem("Save");
    private final MenuItem openItem = new MenuItem("Open");
    private final MenuItem advancedItem = new MenuItem("Advanced mode");
    private final MenuItem exitItem = new MenuItem("Exit");
    private final FileChooser fileChooser = new FileChooser();

    public MainView(MainViewModel mainViewModel) {
        this.mainViewModel = mainViewModel;

        advancedItem.textProperty().bind(mainViewModel.advancedOrBasicProperty());

        configTop();

        this.setTop(menuBar);
        this.setLeft(new CatalogView(mainViewModel));
        this.setCenter(new ProgramView(mainViewModel));
        this.setRight(new SheetView(mainViewModel));

        configMenuActions();
    }

    private void configTop() {
        menuBar.getMenus().add(fileMenu);
        fileMenu.getItems().addAll(openItem, saveItem, advancedItem, exitItem);
        fileChooser.setTitle("Scratch Program");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Scratch Files", "*.scr")
        );
    }

    private void configMenuActions() {
        openItem.setOnAction(e -> {
            File file = selectFile();
            if (file != null) {
                mainViewModel.openProgram(file);
            }
        });
        saveItem.setOnAction(e -> {
            File file = selectSaveFile();
            if (file != null) {
                mainViewModel.saveProgram(file);
            }
        });
        advancedItem.setOnAction(e -> {
            mainViewModel.togglePolygonAdvancedMode();
        });
    }

    private File selectFile() {
        File file = fileChooser.showOpenDialog(null);
        return file;
    }

    private File selectSaveFile() {
        File file = fileChooser.showSaveDialog(null);
        return file;
    }
}