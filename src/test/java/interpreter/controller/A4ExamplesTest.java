package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class A4ExamplesTest {

    @TempDir
    Path dir;

    // Executes a program using the controller
    private PrgState run(IStmt program) throws MyException, InterruptedException {

        PrgState state = PrgState.of(program);

        Repository repo = new Repository(
                state,
                dir.resolve("log.txt").toString()
        );

        Controller controller = new Controller(repo, false);

        controller.allStep();

        return state;
    }

    // EX6: Tests reference allocation
    @Test
    void testExample6()  throws MyException, InterruptedException {

        PrgState state = run(Examples.EX6);

        assertEquals(
                new RefValue(1, new IntType()),
                state.getOut().get(0)
        );

        assertEquals(
                new RefValue(2, new RefType(new IntType())),
                state.getOut().get(1)
        );

        assertEquals(2, state.getOut().size());
    }

    // EX7: Tests reading from the heap
    @Test
    void testExample7() throws MyException, InterruptedException {

        PrgState state = run(Examples.EX7);

        assertEquals(new IntValue(20), state.getOut().get(0));
        assertEquals(new IntValue(25), state.getOut().get(1));
    }

    // EX8: Tests writing to the heap
    @Test
    void testExample8() throws MyException, InterruptedException {

        PrgState state = run(Examples.EX8);

        assertEquals(new IntValue(20), state.getOut().get(0));
        assertEquals(new IntValue(35), state.getOut().get(1));

        assertEquals(
                new IntValue(30),
                state.getHeap().get(1)
        );
    }

    // EX9: Checks that the safe garbage collector keeps nested references
    @Test
    void testExample9() throws MyException, InterruptedException {

        PrgState state = run(Examples.EX9);

        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(20), state.getOut().get(0));

        assertTrue(state.getHeap().isDefined(1));
        assertTrue(state.getHeap().isDefined(2));
        assertTrue(state.getHeap().isDefined(3));
    }

    // EX10: Tests the while loop
    @Test
    void testExample10() throws MyException, InterruptedException {

        PrgState state = run(Examples.EX10);

        assertEquals(
                List.of(
                        new IntValue(4),
                        new IntValue(3),
                        new IntValue(2),
                        new IntValue(1),
                        new IntValue(0)
                ),
                state.getOut().toList()
        );

        assertTrue(state.getExeStack().isEmpty());
    }
}