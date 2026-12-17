package interpreter;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.model.adt.MyStack;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;
import interpreter.view.Examples;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// A7 - Test step by step execution
class RunOneRoundTest {

    // Create a controller for a program
    private Controller controllerFor(IStmt program) {

        return new Controller(
                new Repository(
                        PrgState.of(program),
                        "build/test-log.txt"
                ),
                false
        );
    }

    // Check if fork creates a second program state
    @Test
    void forkCreatesSecondProgramState() throws Exception {

        Controller controller = controllerFor(Examples.EX11);

        try {
            int maxStates = 0;

            while (controller.runOneRound()) {

                maxStates = Math.max(
                        maxStates,
                        controller.getPrgList().size()
                );
            }

            assertEquals(2, maxStates);
            assertTrue(controller.isFinished());

        } finally {
            controller.shutdown();
        }
    }

    // Check the output of step by step execution
    @Test
    void roundByRoundGivesCorrectOutput() throws Exception {

        Controller controller = controllerFor(Examples.EX11);

        try {
            while (controller.runOneRound()) {
                // Execute until the program finishes
            }

            List<String> output = controller.getPrgList()
                    .getFirst()
                    .getOut()
                    .toList()
                    .stream()
                    .map(Object::toString)
                    .toList();

            assertEquals(
                    List.of("10", "30", "32", "30"),
                    output
            );

        } finally {
            controller.shutdown();
        }
    }

    // Compare step by step execution with allStep
    @Test
    void roundByRoundGivesSameOutputAsAllStep() throws Exception {

        Controller stepController = controllerFor(Examples.EX11);
        Controller fullController = controllerFor(Examples.EX11);

        try {
            while (stepController.runOneRound()) {
                // Execute one round at a time
            }

            fullController.allStep();

            var stepOutput = stepController.getPrgList()
                    .getFirst().getOut().toList();

            var fullOutput = fullController.getPrgList()
                    .getFirst().getOut().toList();

            assertEquals(fullOutput, stepOutput);

        } finally {
            stepController.shutdown();
            fullController.shutdown();
        }
    }

    // Check if a finished program stops executing
    @Test
    void finishedProgramIsNotExecutedAgain() throws Exception {

        Controller controller = controllerFor(Examples.EX1);

        try {
            while (controller.runOneRound()) {
                // Execute until the program finishes
            }

            assertTrue(controller.isFinished());
            assertFalse(controller.runOneRound());

        } finally {
            controller.shutdown();
        }
    }

    // Check if the stack returns its elements top first
    @Test
    void stackToListReturnsTopFirst() {

        MyStack<Integer> stack = new MyStack<>();

        stack.push(1);
        stack.push(2);

        assertEquals(List.of(2, 1), stack.toList());
    }
}