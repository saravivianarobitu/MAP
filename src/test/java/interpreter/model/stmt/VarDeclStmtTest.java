package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class VarDeclStmtTest {

    @Test
    void testIntDeclaration() throws MyException {

        IStmt stmt = new VarDeclStmt("a", new IntType());

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                stmt
        );

        stmt.execute(state);

        assertEquals(new IntValue(0),
                state.getSymTable().lookup("a"));
    }

    @Test
    void testBoolDeclaration() throws MyException {

        IStmt stmt = new VarDeclStmt("b", new BoolType());

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                stmt
        );

        stmt.execute(state);

        assertEquals(new BoolValue(false),
                state.getSymTable().lookup("b"));
    }

    @Test
    void testDuplicateDeclaration() throws MyException {

        IStmt stmt = new VarDeclStmt("a", new IntType());

        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                stmt
        );

        stmt.execute(state);

        assertThrows(StatementException.class,
                () -> stmt.execute(state));
    }
}