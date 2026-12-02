package interpreter.controller;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SchedulerTest {

    @TempDir
    Path dir;

    @Test
    void testRemoveCompletedPrograms() throws Exception {

        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        // Complete the second program
        second.oneStep();

        Controller controller = new Controller(
                new Repository(
                        first,
                        dir.resolve("log.txt").toString()
                ),
                false
        );

        List<PrgState> result =
                controller.removeCompletedPrg(
                        List.of(first, second)
                );

        assertEquals(1, result.size());

        assertSame(first, result.get(0));
    }

    @Test
    void testSchedulerExecutesChildThread() throws Exception {

        IStmt program = new ForkStmt(
                new PrintStmt(
                        new ValueExp(new IntValue(32))
                )
        );

        PrgState state = PrgState.of(program);

        Controller controller = new Controller(
                new Repository(
                        state,
                        dir.resolve("log.txt").toString()
                ),
                false
        );

        controller.allStep();

        assertEquals(1, state.getOut().size());

        assertEquals(
                new IntValue(32),
                state.getOut().get(0)
        );
    }

    @Test
    void testParentAndChildExecute() throws Exception {

        IStmt program = new CompStmt(

                new ForkStmt(
                        new PrintStmt(
                                new ValueExp(new IntValue(32))
                        )
                ),

                new PrintStmt(
                        new ValueExp(new IntValue(10))
                )
        );

        PrgState state = PrgState.of(program);

        Controller controller = new Controller(
                new Repository(
                        state,
                        dir.resolve("log.txt").toString()
                ),
                false
        );

        controller.allStep();

        assertEquals(2, state.getOut().size());

        assertTrue(
                state.getOut().toList()
                        .contains(new IntValue(10))
        );

        assertTrue(
                state.getOut().toList()
                        .contains(new IntValue(32))
        );
    }

    @Test
    void testNestedFork() throws Exception {

        IStmt program = new ForkStmt(
                new ForkStmt(
                        new PrintStmt(
                                new ValueExp(new IntValue(100))
                        )
                )
        );

        PrgState state = PrgState.of(program);

        Controller controller = new Controller(
                new Repository(
                        state,
                        dir.resolve("log.txt").toString()
                ),
                false
        );

        controller.allStep();

        assertEquals(1, state.getOut().size());

        assertEquals(
                new IntValue(100),
                state.getOut().get(0)
        );
    }

    @Test
    void testWorkerExceptionIsPropagated() {

        IStmt program = new ForkStmt(
                new AssignStmt(
                        "undeclared",
                        new ValueExp(new IntValue(10))
                )
        );

        PrgState state = PrgState.of(program);

        Controller controller = new Controller(
                new Repository(
                        state,
                        dir.resolve("log.txt").toString()
                ),
                false
        );

        assertThrows(
                StatementException.class,
                () -> controller.allStep()
        );
    }
}