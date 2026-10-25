package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.ValueExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AssignStmtTest {

    @Test
    void testAssignment() throws MyException {

        IStmt stmt = new AssignStmt(
                "a",
                new ValueExp(new IntValue(10))
        );

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                stmt
        );

        state.getSymTable().put("a", new IntValue(0));

        stmt.execute(state);

        assertEquals(new IntValue(10),
                state.getSymTable().lookup("a"));
    }

    @Test
    void testUndeclaredVariable() {

        IStmt stmt = new AssignStmt(
                "a",
                new ValueExp(new IntValue(10))
        );

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                stmt
        );

        assertThrows(StatementException.class,
                () -> stmt.execute(state));
    }

    @Test
    void testWrongType() {

        IStmt stmt = new AssignStmt(
                "a",
                new ValueExp(new BoolValue(true))
        );

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                stmt
        );

        state.getSymTable().put("a", new IntValue(0));

        assertThrows(StatementException.class,
                () -> stmt.execute(state));
    }
}