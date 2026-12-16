package interpreter.view.gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// A7 - JavaFX application
public class InterpreterApp extends Application {

    @Override
    public void start(Stage stage) {

        var root = new VBox();

        stage.setScene(new Scene(root, 760, 420));

        stage.setTitle("Toy interpreter - select a program");

        stage.show();
    }
}