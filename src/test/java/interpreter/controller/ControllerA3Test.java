package interpreter.controller;

import interpreter.model.PrgState;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class ControllerA3Test {

    @TempDir
    Path dir;

    @Test
    void testExample4() throws Exception {

        Path input = dir.resolve("test.in");

        Files.writeString(input, "15\n50\n");

        PrgState state = PrgState.of(
                Examples.fileExample(input.toString())
        );

        Repository repo = new Repository(
                state,
                dir.resolve("log4.txt").toString()
        );

        Controller controller = new Controller(repo, false);

        controller.allStep();

        assertEquals(
                new IntValue(15),
                state.getOut().get(0)
        );

        assertEquals(
                new IntValue(50),
                state.getOut().get(1)
        );

        assertTrue(
                state.getFileTable().toMap().isEmpty()
        );
    }

    @Test
    void testExample5() throws Exception {

        PrgState state = PrgState.of(Examples.EX5);

        Repository repo = new Repository(
                state,
                dir.resolve("log5.txt").toString()
        );

        Controller controller = new Controller(repo, false);

        controller.allStep();

        assertEquals(
                new IntValue(5),
                state.getOut().get(0)
        );
    }

    @Test
    void testLogging() throws Exception {

        PrgState state = PrgState.of(Examples.EX1);

        Path log = dir.resolve("log1.txt");

        Repository repo = new Repository(
                state,
                log.toString()
        );

        Controller controller = new Controller(repo, false);

        controller.allStep();

        String content = Files.readString(log);

        int a = content.indexOf("ExeStack:");
        int b = content.indexOf("SymTable:");
        int c = content.indexOf("Out:");
        int d = content.indexOf("FileTable:");

        assertTrue(a >= 0);
        assertTrue(a < b);
        assertTrue(b < c);
        assertTrue(c < d);
    }

    @Test
    void testEmptyFile() throws Exception {

        Path input = dir.resolve("empty.in");

        Files.writeString(input, "");

        PrgState state = PrgState.of(
                Examples.fileExample(input.toString())
        );

        Repository repo = new Repository(
                state,
                dir.resolve("emptyLog.txt").toString()
        );

        Controller controller = new Controller(repo, false);

        controller.allStep();

        assertEquals(
                new IntValue(0),
                state.getOut().get(0)
        );

        assertEquals(
                new IntValue(0),
                state.getOut().get(1)
        );

        assertTrue(
                state.getFileTable().toMap().isEmpty()
        );
    }
}