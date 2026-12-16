package interpreter.view.gui;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.model.value.IValue;
import interpreter.exceptions.MyException;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;

// A7 - Controller for the main program window
public class ProgramViewController {

    @FXML
    private TextField stateCount;

    @FXML
    private ListView<Integer> prgStateIds;

    @FXML
    private ListView<String> exeStack, out, fileTable;

    @FXML
    private TableView<Map.Entry<String, IValue>> symTable;

    @FXML
    private TableColumn<Map.Entry<String, IValue>, String> symName, symValue;

    @FXML
    private TableView<Map.Entry<Integer, IValue>> heap;

    @FXML
    private TableColumn<Map.Entry<Integer, IValue>, Integer> heapAddress;

    @FXML
    private TableColumn<Map.Entry<Integer, IValue>, String> heapValue;

    @FXML
    private Button runButton;

    private Controller controller;

    @FXML
    private void initialize() {

        // Configure Symbol Table columns
        symName.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getKey()));

        symValue.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().getValue().toString()));

        // Configure Heap columns
        heapAddress.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getKey()));

        heapValue.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().getValue().toString()));

        // Update the selected thread
        prgStateIds.getSelectionModel()
                .selectedItemProperty()
                .subscribe(this::showState);
    }

    // Set the interpreter controller
    public void setController(Controller controller) {
        this.controller = controller;
        refresh();
    }

    // Refresh all graphical components
    private void refresh() {

        List<PrgState> states = controller.getPrgList();

        stateCount.setText(String.valueOf(states.size()));

        // Remember the selected thread
        Integer selected =
                prgStateIds.getSelectionModel().getSelectedItem();

        // Update program state IDs
        prgStateIds.getItems().setAll(
                states.stream().map(PrgState::getId).toList()
        );

        // Shared structures
        if (!states.isEmpty()) {

            PrgState any = states.getFirst();

            heap.getItems().setAll(
                    any.getHeap().getContent().entrySet());

            out.getItems().setAll(
                    strings(any.getOut().toList()));

            fileTable.getItems().setAll(
                    strings(any.getFileTable().toMap().keySet()));
        }

        // Restore the selected thread
        if (selected != null &&
                prgStateIds.getItems().contains(selected)) {

            prgStateIds.getSelectionModel().select(selected);

        } else {
            prgStateIds.getSelectionModel().selectFirst();
        }

        // Refresh the selected thread even if its ID did not change
        showState(prgStateIds.getSelectionModel().getSelectedItem());
    }

    // Display the structures of the selected thread
    private void showState(Integer id) {

        symTable.getItems().clear();
        exeStack.getItems().clear();

        if (id == null || controller == null) {
            return;
        }

        controller.getPrgList().stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .ifPresent(p -> {

                    symTable.getItems().setAll(
                            p.getSymTable().toMap().entrySet());

                    exeStack.getItems().setAll(
                            strings(p.getExeStack().toList()));
                });
    }

    // Convert objects to strings for ListViews
    private static List<String> strings(Collection<?> values) {
        return values.stream()
                .map(Object::toString)
                .toList();
    }

    // A7 - Execute one round and refresh the GUI
    @FXML
    private void handleRunOneStep() {

        try {

            // Execute one step for every active program state
            controller.runOneRound();

        } catch (MyException e) {

            // Stop execution when an error occurs
            runButton.setDisable(true);
            controller.shutdown();

            new Alert(
                    Alert.AlertType.ERROR,
                    "Execution error: " + e.getMessage()
            ).showAndWait();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            runButton.setDisable(true);
            controller.shutdown();
        }

        // Update all graphical components
        refresh();

        // Check if the program has finished
        if (controller.isFinished() && !runButton.isDisabled()) {

            runButton.setDisable(true);
            controller.shutdown();

            new Alert(
                    Alert.AlertType.INFORMATION,
                    "The program has finished."
            ).showAndWait();
        }
    }
}