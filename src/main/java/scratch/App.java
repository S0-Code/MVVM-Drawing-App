package scratch;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import scratch.model.Program;
import scratch.view.MainView;
import scratch.viewmodel.MainViewModel;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {

//        Label label = new Label("Hello ANC4 2526");
//        label.setFont(new Font(25));
//        Pane pane = new StackPane();
//        pane.getChildren().add(label);
        Program choosenActions = new Program();
        MainViewModel mainViewModel = new MainViewModel(choosenActions);
//        Scene scene = new Scene(pane, 640, 480);
        Scene scene = new Scene(new MainView(mainViewModel));

        primaryStage.setTitle("Scratch");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}