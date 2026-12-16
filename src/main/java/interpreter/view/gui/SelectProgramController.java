package interpreter.view.gui;

import interpreter.model.stmt.IStmt;
import interpreter.view.Examples;
import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.repository.Repository;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.io.IOException;

// A7 - Controller for the program selection window
public class SelectProgramController {

    @FXML
    private ListView<IStmt> programs;

    @FXML
    private Button runButton;

    @FXML
    private void initialize() {

        // Load all example programs
        programs.getItems().setAll(Examples.all());

        // Disable Run when no program is selected
        runButton.disableProperty().bind(
                programs.getSelectionModel()
                        .selectedItemProperty().isNull()
        );

        // Run the program on double-click
        programs.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 &&
                    !programs.getSelectionModel().isEmpty()) {
                handleRun();
            }
        });
    }

    @FXML
    private void handleRun() {

        IStmt program = programs.getSelectionModel().getSelectedItem();

        int number =
                programs.getSelectionModel().getSelectedIndex() + 1;

        if (program == null) {
            return;
        }

        try {

            // A6 - Static type checking
            program.typecheck(new MyDictionary<>());

            // Create the interpreter structures
            var repo = new Repository(
                    PrgState.of(program),
                    "log" + number + ".txt"
            );

            openProgramWindow(
                    new Controller(repo, true),
                    "Example " + number
            );

        } catch (MyException e) {

            new Alert(
                    Alert.AlertType.ERROR,
                    "The program is not well typed:\n" + e.getMessage()
            ).showAndWait();

        } catch (IOException e) {

            new Alert(
                    Alert.AlertType.ERROR,
                    "Cannot open the program window: " + e.getMessage()
            ).showAndWait();
        }
    }

    // A7 - Open the main program window
    private void openProgramWindow(Controller controller, String title)
            throws IOException {

        var loader = new FXMLLoader(
                getClass().getResource("program-view.fxml")
        );

        Parent root = loader.load();

        ProgramViewController view = loader.getController();

        view.setController(controller);

        Stage stage = new Stage();

        stage.setTitle(title);

        stage.setScene(new Scene(root));

        // Shut down the executor when the window closes
        stage.setOnHidden(e -> controller.shutdown());

        stage.show();
    }
}