package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PrgStateConcurrencyTest {

    @Test
    void testUniqueIds() {

        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void testIsNotCompleted() throws MyException {

        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.isNotCompleted());

        state.oneStep();

        assertFalse(state.isNotCompleted());
    }

    @Test
    void testOneStepReturnsEmptyOptional() throws MyException {

        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.oneStep().isEmpty());
    }

    @Test
    void testOneStepOnEmptyStackThrows() throws MyException {

        PrgState state = PrgState.of(new NopStmt());

        state.oneStep();

        assertThrows(StatementException.class,
                () -> state.oneStep());
    }

    @Test
    void testOneStepExecutesStatement() throws MyException {

        PrgState state = PrgState.of(
                new VarDeclStmt("v", new IntType())
        );

        state.oneStep();

        assertEquals(new IntValue(0),
                state.getSymTable().lookup("v"));

        assertFalse(state.isNotCompleted());
    }

    @Test
    void testIdAppearsInLog() {

        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.toLogString()
                .startsWith("Id: " + state.getId() + "\n"));
    }

    @Test
    void testIdAppearsInToString() {

        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.toString()
                .startsWith("Id: " + state.getId() + "\n"));
    }
}