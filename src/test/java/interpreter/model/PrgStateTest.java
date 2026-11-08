package interpreter.model;

import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PrgStateTest {

    @Test
    void testFileTableInitiallyEmpty() {

        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void testProgramIsAddedToStack() throws Exception {

        var program = new NopStmt();

        PrgState state = PrgState.of(program);

        assertEquals(program, state.getExeStack().pop());
    }

    @Test
    void testStructuresInitiallyEmpty() {

        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.getSymTable().toMap().isEmpty());

        assertTrue(state.getOut().toList().isEmpty());
    }
}