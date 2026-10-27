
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

public class IfStmtTest {

    @Test
    void testTrueCondition() throws MyException {

        IStmt thenS = new NopStmt();
        IStmt elseS = new NopStmt();

        IStmt stmt = new IfStmt(
                new ValueExp(new BoolValue(true)),
                thenS,
                elseS
        );

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                stmt
        );

        state.getExeStack().pop();
        stmt.execute(state);

        assertSame(thenS, state.getExeStack().pop());
        assertTrue(state.getExeStack().isEmpty());
    }

    @Test
    void testFalseCondition() throws MyException {

        IStmt thenS = new NopStmt();
        IStmt elseS = new NopStmt();

        IStmt stmt = new IfStmt(
                new ValueExp(new BoolValue(false)),
                thenS,
                elseS
        );

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                stmt
        );

        state.getExeStack().pop();
        stmt.execute(state);

        assertSame(elseS, state.getExeStack().pop());
        assertTrue(state.getExeStack().isEmpty());
    }

    @Test
    void testWrongConditionType() {

        IStmt stmt = new IfStmt(
                new ValueExp(new IntValue(10)),
                new NopStmt(),
                new NopStmt()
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
}
