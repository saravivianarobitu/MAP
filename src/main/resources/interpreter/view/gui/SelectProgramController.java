package interpreter.view.gui;

import interpreter.model.stmt.IStmt;
import interpreter.view.Examples;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;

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

        // Get the selected program
        IStmt program = programs.getSelectionModel().getSelectedItem();

        // Temporary output for testing
        System.out.println(program);
    }
}