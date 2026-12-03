package interpreter.controller;

import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class MultiThreadGarbageCollectorTest {

    @TempDir
    Path dir;

    @Test
    void testGarbageCollectorKeepsReferencesFromAllThreads()
            throws Exception {

        PrgState parent = PrgState.of(new NopStmt());

        new VarDeclStmt(
                "a",
                new RefType(new IntType())
        ).execute(parent);

        new NewStmt(
                "a",
                new ValueExp(new IntValue(20))
        ).execute(parent);

        // Create the child with a copy of the SymTable
        PrgState child = new ForkStmt(new NopStmt())
                .execute(parent).orElseThrow();

        // Parent receives a new heap address
        new NewStmt(
                "a",
                new ValueExp(new IntValue(30))
        ).execute(parent);

        // Allocate an unreachable heap location
        parent.getHeap().allocate(new IntValue(50));

        Controller controller = new Controller(
                new Repository(
                        parent,
                        dir.resolve("log.txt").toString()
                ),
                false
        );

        controller.collectGarbage(
                List.of(parent, child)
        );

        // Both referenced addresses must remain
        assertEquals(
                Set.of(1, 2),
                parent.getHeap().getContent().keySet()
        );

        assertEquals(
                new IntValue(20),
                child.getHeap().get(1)
        );

        assertEquals(
                new IntValue(30),
                parent.getHeap().get(2)
        );

        // Unreachable address must be removed
        assertFalse(parent.getHeap().isDefined(3));
    }

    @Test
    void testGarbageCollectorKeepsIndirectReferences()
            throws Exception {

        PrgState parent = PrgState.of(new NopStmt());

        new VarDeclStmt(
                "a",
                new RefType(new IntType())
        ).execute(parent);

        new NewStmt(
                "a",
                new ValueExp(new IntValue(20))
        ).execute(parent);

        new VarDeclStmt(
                "b",
                new RefType(new RefType(new IntType()))
        ).execute(parent);

        new NewStmt(
                "b",
                new VarExp("a")
        ).execute(parent);

        PrgState child = new ForkStmt(new NopStmt())
                .execute(parent).orElseThrow();

        // Remove the direct reference from the child
        child.getSymTable().update(
                "a",
                new RefValue(0, new IntType())
        );

        // Remove the reference to b from the parent
        parent.getSymTable().update(
                "b",
                new RefValue(
                        0,
                        new RefType(new IntType())
                )
        );

        // Parent receives a new address
        new NewStmt(
                "a",
                new ValueExp(new IntValue(30))
        ).execute(parent);

        // Allocate garbage
        parent.getHeap().allocate(new IntValue(50));

        Controller controller = new Controller(
                new Repository(
                        parent,
                        dir.resolve("log.txt").toString()
                ),
                false
        );

        controller.collectGarbage(
                List.of(parent, child)
        );

        assertEquals(
                Set.of(1, 2, 3),
                parent.getHeap().getContent().keySet()
        );

        assertFalse(parent.getHeap().isDefined(4));
    }

    @Test
    void testGarbageCollectorDuringConcurrentExecution()
            throws Exception {

        // Ref int a;
        // new(a, 20);
        // fork(print(rH(a)));
        // new(a, 30);
        // print(rH(a));

        IStmt program = new CompStmt(
                new VarDeclStmt(
                        "a",
                        new RefType(new IntType())
                ),
                new CompStmt(
                        new NewStmt(
                                "a",
                                new ValueExp(new IntValue(20))
                        ),
                        new CompStmt(
                                new ForkStmt(
                                        new PrintStmt(
                                                new ReadHeapExp(
                                                        new VarExp("a")
                                                )
                                        )
                                ),
                                new CompStmt(
                                        new NewStmt(
                                                "a",
                                                new ValueExp(new IntValue(30))
                                        ),
                                        new PrintStmt(
                                                new ReadHeapExp(
                                                        new VarExp("a")
                                                )
                                        )
                                )
                        )
                )
        );

        PrgState state = PrgState.of(program);

        Controller controller = new Controller(
                new Repository(
                        state,
                        dir.resolve("log.txt").toString()
                ),
                false
        );

        controller.allStep();

        assertEquals(2, state.getOut().size());

        assertTrue(
                state.getOut().toList()
                        .contains(new IntValue(20))
        );

        assertTrue(
                state.getOut().toList()
                        .contains(new IntValue(30))
        );
    }

    @Test
    void testGarbageCollectorWithEmptyProgramList() {

        PrgState state = PrgState.of(new NopStmt());

        Controller controller = new Controller(
                new Repository(
                        state,
                        dir.resolve("log.txt").toString()
                ),
                false
        );

        assertDoesNotThrow(
                () -> controller.collectGarbage(List.of())
        );
    }
}