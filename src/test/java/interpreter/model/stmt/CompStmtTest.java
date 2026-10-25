package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import org.junit.jupiter.api.Test;
import interpreter.exceptions.MyException;

import static org.junit.jupiter.api.Assertions.*;

public class CompStmtTest {

    @Test
    void testExecutionOrder() throws MyException {

        IStmt first = new NopStmt();
        IStmt second = new NopStmt();

        IStmt program = new CompStmt(first, second);

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                program
        );

        state.getExeStack().pop();

        program.execute(state);

        assertSame(first, state.getExeStack().pop());
        assertSame(second, state.getExeStack().pop());
    }
}