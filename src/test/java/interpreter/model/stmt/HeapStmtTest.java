package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HeapStmtTest {

    private PrgState state;

    @BeforeEach
    void setUp() throws MyException {
        state = PrgState.of(new NopStmt());

        // Declare a reference variable
        new VarDeclStmt("v", new RefType(new IntType())).execute(state);
    }

    // Tests memory allocation
    @Test
    void testNewStmt() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);

        assertEquals(
                new RefValue(1, new IntType()),
                state.getSymTable().lookup("v")
        );

        assertEquals(new IntValue(20), state.getHeap().get(1));
    }

    // Tests writing a new value to the heap
    @Test
    void testWriteHeapStmt() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);

        new WriteHeapStmt("v", new ValueExp(new IntValue(30))).execute(state);

        assertEquals(new IntValue(30), state.getHeap().get(1));
    }

    // Tests allocation with an undeclared variable
    @Test
    void testNewUndeclaredVariable() {
        assertThrows(
                StatementException.class,
                () -> new NewStmt("x", new ValueExp(new IntValue(20)))
                        .execute(state)
        );
    }

    // Tests allocation with the wrong type
    @Test
    void testNewWrongType() {
        assertThrows(
                StatementException.class,
                () -> new NewStmt("v", new ValueExp(new BoolValue(true)))
                        .execute(state)
        );
    }

    // Tests writing to an invalid address
    @Test
    void testWriteInvalidAddress() {
        assertThrows(
                StatementException.class,
                () -> new WriteHeapStmt("v", new ValueExp(new IntValue(30)))
                        .execute(state)
        );
    }

    // Tests writing a value with the wrong type
    @Test
    void testWriteWrongType() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);

        assertThrows(
                StatementException.class,
                () -> new WriteHeapStmt("v", new ValueExp(new BoolValue(true)))
                        .execute(state)
        );
    }

    // Tests allocation on a non-reference variable
    @Test
    void testNewNonReferenceVariable() throws MyException {
        new VarDeclStmt("x", new IntType()).execute(state);

        assertThrows(
                StatementException.class,
                () -> new NewStmt("x", new ValueExp(new IntValue(20)))
                        .execute(state)
        );
    }

    // Tests writing to a non-reference variable
    @Test
    void testWriteNonReferenceVariable() throws MyException {
        new VarDeclStmt("x", new IntType()).execute(state);

        assertThrows(
                StatementException.class,
                () -> new WriteHeapStmt("x", new ValueExp(new IntValue(30)))
                        .execute(state)
        );
    }
}