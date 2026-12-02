package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ForkStmtTest {

    @Test
    void testForkCreatesNewProgramState() throws MyException {

        PrgState parent = PrgState.of(new NopStmt());

        ForkStmt fork = new ForkStmt(new NopStmt());

        var result = fork.execute(parent);

        assertTrue(result.isPresent());

        PrgState child = result.orElseThrow();

        assertNotSame(parent, child);
        assertNotEquals(parent.getId(), child.getId());
    }

    @Test
    void testChildHasIndependentExeStack() throws MyException {

        PrgState parent = PrgState.of(new NopStmt());

        IStmt body = new PrintStmt(
                new ValueExp(new IntValue(10))
        );

        PrgState child = new ForkStmt(body)
                .execute(parent).orElseThrow();

        assertNotSame(
                parent.getExeStack(),
                child.getExeStack()
        );

        assertEquals(
                body,
                child.getExeStack().toList().get(0)
        );

        child.oneStep();

        assertTrue(child.getExeStack().isEmpty());

        assertFalse(parent.getExeStack().isEmpty());
    }

    @Test
    void testChildReceivesCopyOfSymTable() throws MyException {

        PrgState parent = PrgState.of(new NopStmt());

        new VarDeclStmt("v", new IntType()).execute(parent);

        new AssignStmt(
                "v",
                new ValueExp(new IntValue(10))
        ).execute(parent);

        PrgState child = new ForkStmt(new NopStmt())
                .execute(parent).orElseThrow();

        assertNotSame(
                parent.getSymTable(),
                child.getSymTable()
        );

        assertEquals(
                parent.getSymTable().toMap(),
                child.getSymTable().toMap()
        );
    }

    @Test
    void testChildVariableChangeDoesNotAffectParent()
            throws MyException {

        PrgState parent = PrgState.of(new NopStmt());

        new VarDeclStmt("v", new IntType()).execute(parent);

        new AssignStmt(
                "v",
                new ValueExp(new IntValue(10))
        ).execute(parent);

        IStmt body = new AssignStmt(
                "v",
                new ValueExp(new IntValue(32))
        );

        PrgState child = new ForkStmt(body)
                .execute(parent).orElseThrow();

        child.oneStep();

        assertEquals(
                new IntValue(10),
                parent.getSymTable().lookup("v")
        );

        assertEquals(
                new IntValue(32),
                child.getSymTable().lookup("v")
        );
    }

    @Test
    void testParentAndChildShareStructures()
            throws MyException {

        PrgState parent = PrgState.of(new NopStmt());

        PrgState child = new ForkStmt(new NopStmt())
                .execute(parent).orElseThrow();

        assertSame(parent.getHeap(), child.getHeap());

        assertSame(parent.getOut(), child.getOut());

        assertSame(
                parent.getFileTable(),
                child.getFileTable()
        );
    }

    @Test
    void testChildHeapChangeIsVisibleToParent()
            throws MyException {

        PrgState parent = PrgState.of(new NopStmt());

        new VarDeclStmt(
                "a",
                new RefType(new IntType())
        ).execute(parent);

        new NewStmt(
                "a",
                new ValueExp(new IntValue(22))
        ).execute(parent);

        IStmt body = new WriteHeapStmt(
                "a",
                new ValueExp(new IntValue(30))
        );

        PrgState child = new ForkStmt(body)
                .execute(parent).orElseThrow();

        child.oneStep();

        assertEquals(
                new IntValue(30),
                parent.getHeap().get(1)
        );
    }

    @Test
    void testChildOutputIsVisibleToParent()
            throws MyException {

        PrgState parent = PrgState.of(new NopStmt());

        IStmt body = new PrintStmt(
                new ValueExp(new IntValue(32))
        );

        PrgState child = new ForkStmt(body)
                .execute(parent).orElseThrow();

        child.oneStep();

        assertEquals(1, parent.getOut().size());

        assertEquals(
                new IntValue(32),
                parent.getOut().get(0)
        );
    }
}