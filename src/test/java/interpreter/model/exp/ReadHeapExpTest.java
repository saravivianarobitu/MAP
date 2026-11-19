package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ReadHeapExpTest {

    private PrgState state;

    @BeforeEach
    void setUp() throws MyException {
        state = PrgState.of(new NopStmt());

        // Declare a reference variable
        new VarDeclStmt("v", new RefType(new IntType())).execute(state);
    }

    // Tests reading a value from the heap
    @Test
    void testReadHeap() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);

        ReadHeapExp exp = new ReadHeapExp(new VarExp("v"));

        assertEquals(
                new IntValue(20),
                exp.eval(state.getSymTable(), state.getHeap())
        );
    }

    // Tests reading from a non-reference
    @Test
    void testReadNonReference() {
        ReadHeapExp exp = new ReadHeapExp(
                new ValueExp(new IntValue(20))
        );

        assertThrows(
                ExpressionException.class,
                () -> exp.eval(state.getSymTable(), state.getHeap())
        );
    }

    // Tests reading an invalid address
    @Test
    void testReadInvalidAddress() {
        ReadHeapExp exp = new ReadHeapExp(
                new ValueExp(new RefValue(5, new IntType()))
        );

        assertThrows(
                ExpressionException.class,
                () -> exp.eval(state.getSymTable(), state.getHeap())
        );
    }
}