package scratch;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import scratch.model.Catalog;
import scratch.model.Pen;
import scratch.model.Program;
import scratch.model.Sheet;
import scratch.view.MainView;
import scratch.viewmodel.MainViewModel;


public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        Program choosenActions = new Program();
        Pen pen = Catalog.getPen();
        Sheet sheet = new Sheet(pen);
        MainViewModel mainViewModel = new MainViewModel(choosenActions, sheet);
        Scene scene = new Scene(new MainView(mainViewModel));

        primaryStage.setTitle("Scratch");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}