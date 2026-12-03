package interpreter.controller;

import interpreter.model.PrgState;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.model.type.IntType;
import interpreter.repository.Repository;
import interpreter.view.Examples;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class A5ExamplesTest {

    @TempDir
    Path dir;

    @Test
    void testExample11Output() throws Exception {

        PrgState state = PrgState.of(Examples.EX11);

        Controller controller = new Controller(
                new Repository(
                        state,
                        dir.resolve("log11.txt").toString()
                ),
                false
        );

        controller.allStep();

        assertEquals(
                List.of(
                        new IntValue(10),
                        new IntValue(30),
                        new IntValue(32),
                        new IntValue(30)
                ),
                state.getOut().toList()
        );
    }

    @Test
    void testExample11ParentSymTable() throws Exception {

        PrgState state = PrgState.of(Examples.EX11);

        Controller controller = new Controller(
                new Repository(
                        state,
                        dir.resolve("log11.txt").toString()
                ),
                false
        );

        controller.allStep();

        // The child's assignment does not affect the parent
        assertEquals(
                new IntValue(10),
                state.getSymTable().lookup("v")
        );

        assertEquals(
                new RefValue(1, new IntType()),
                state.getSymTable().lookup("a")
        );
    }

    @Test
    void testExample11SharedHeap() throws Exception {

        PrgState state = PrgState.of(Examples.EX11);

        Controller controller = new Controller(
                new Repository(
                        state,
                        dir.resolve("log11.txt").toString()
                ),
                false
        );

        controller.allStep();

        // The heap was modified by the child
        assertEquals(
                new IntValue(30),
                state.getHeap().get(1)
        );

        assertEquals(
                1,
                state.getHeap().getContent().size()
        );
    }

    @Test
    void testExample11LogsBothThreads() throws Exception {

        PrgState state = PrgState.of(Examples.EX11);

        Path logFile = dir.resolve("log11.txt");

        Controller controller = new Controller(
                new Repository(state, logFile.toString()),
                false
        );

        controller.allStep();

        String content = Files.readString(logFile);

        // Count distinct program state IDs in the log
        long numberOfThreads = content.lines()
                .filter(line -> line.startsWith("Id: "))
                .distinct()
                .count();

        assertEquals(2, numberOfThreads);

        assertTrue(content.contains("ExeStack:"));
        assertTrue(content.contains("SymTable:"));
        assertTrue(content.contains("Out:"));
        assertTrue(content.contains("FileTable:"));
        assertTrue(content.contains("Heap:"));
    }

    @Test
    void testExample11AllThreadsAreCompleted() throws Exception {

        PrgState state = PrgState.of(Examples.EX11);

        Repository repo = new Repository(
                state,
                dir.resolve("log11.txt").toString()
        );

        Controller controller = new Controller(repo, false);

        controller.allStep();

        assertFalse(state.isNotCompleted());

        assertTrue(
                repo.getPrgList().stream()
                        .noneMatch(PrgState::isNotCompleted)
        );
    }
}