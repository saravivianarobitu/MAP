
package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.ExpressionException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PrintStmtTest {

    @Test
    void testPrintValue() throws MyException {

        IStmt stmt = new PrintStmt(
                new ValueExp(new IntValue(10))
        );

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                stmt
        );

        stmt.execute(state);

        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(10), state.getOut().get(0));
    }

    @Test
    void testPrintVariable() throws MyException {

        IStmt stmt = new PrintStmt(new VarExp("a"));

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                stmt
        );

        state.getSymTable().put("a", new IntValue(20));

        stmt.execute(state);

        assertEquals(new IntValue(20), state.getOut().get(0));
    }

    @Test
    void testUndefinedVariable() {

        IStmt stmt = new PrintStmt(new VarExp("a"));

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                stmt
        );

        assertThrows(ExpressionException.class,
                () -> stmt.execute(state));
    }
}
