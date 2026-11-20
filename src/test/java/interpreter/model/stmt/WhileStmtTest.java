package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.*;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WhileStmtTest {

    // Creates and executes a countdown loop
    private PrgState runLoop(int start) throws MyException {

        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(start))),
                        new WhileStmt(
                                new RelationalExp(
                                        RelOp.GT,
                                        new VarExp("v"),
                                        new ValueExp(new IntValue(0))
                                ),
                                new CompStmt(
                                        new PrintStmt(new VarExp("v")),
                                        new AssignStmt("v",
                                                new ArithExp(
                                                        ArithOp.SUB,
                                                        new VarExp("v"),
                                                        new ValueExp(new IntValue(1))
                                                )
                                        )
                                )
                        )
                )
        );

        PrgState state = PrgState.of(program);

        // Execute until the stack is empty
        while (!state.getExeStack().isEmpty()) {
            state.getExeStack().pop().execute(state);
        }

        return state;
    }

    // Tests a loop with zero iterations
    @Test
    void testZeroIterations() throws MyException {
        PrgState state = runLoop(0);

        assertEquals(0, state.getOut().size());
    }

    // Tests a loop with one iteration
    @Test
    void testOneIteration() throws MyException {
        PrgState state = runLoop(1);

        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(1), state.getOut().get(0));
    }

    // Tests a loop with several iterations
    @Test
    void testSeveralIterations() throws MyException {
        PrgState state = runLoop(4);

        assertEquals(4, state.getOut().size());

        assertEquals(new IntValue(4), state.getOut().get(0));
        assertEquals(new IntValue(3), state.getOut().get(1));
        assertEquals(new IntValue(2), state.getOut().get(2));
        assertEquals(new IntValue(1), state.getOut().get(3));

        assertEquals(new IntValue(0), state.getSymTable().lookup("v"));
    }

    // Tests an invalid loop condition
    @Test
    void testNonBooleanCondition() {
        PrgState state = PrgState.of(new NopStmt());

        WhileStmt loop = new WhileStmt(
                new ValueExp(new IntValue(1)),
                new NopStmt()
        );

        assertThrows(
                StatementException.class,
                () -> loop.execute(state)
        );
    }
}