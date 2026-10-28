
package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import interpreter.view.Examples;
import interpreter.model.stmt.*;
import static org.junit.jupiter.api.Assertions.*;

public class ControllerTest {

    @Test
    void testSimpleProgram() throws MyException {

        // int v; v = 2; print(v)
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v",
                                new ValueExp(new IntValue(2))),
                        new PrintStmt(new VarExp("v"))
                )
        );

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                program
        );

        Controller controller = new Controller(
                new Repository(state), false
        );

        controller.allStep();

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
        assertEquals(1, state.getOut().size());
    }

    @Test
    void testEmptyStack() throws MyException {

        IStmt program = new NopStmt();

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                program
        );

        Controller controller = new Controller(
                new Repository(state), false
        );

        controller.oneStep(state);

        assertThrows(StatementException.class,
                () -> controller.oneStep(state));
    }


    @Test
    void testExample2() throws MyException {

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                Examples.EX2
        );

        Controller controller = new Controller(
                new Repository(state), false
        );

        controller.allStep();

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void testExample3() throws MyException {

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                Examples.EX3
        );

        Controller controller = new Controller(
                new Repository(state), false
        );

        controller.allStep();

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

}
