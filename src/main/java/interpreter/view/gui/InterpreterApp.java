package interpreter.view.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

// A7 - JavaFX application
public class InterpreterApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        // Load the selection window from FXML
        var loader = new FXMLLoader(
                InterpreterApp.class.getResource("select-program.fxml")
        );

        stage.setScene(new Scene(loader.load()));

        stage.setTitle("Toy interpreter - select a program");

        stage.show();
    }
}