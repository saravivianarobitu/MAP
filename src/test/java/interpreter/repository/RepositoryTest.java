package interpreter.repository;

import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RepositoryTest {

    @TempDir
    Path dir;

    @Test
    void testGetPrgList() {

        PrgState state = PrgState.of(new NopStmt());

        IRepository repo = new Repository(state);

        assertEquals(1, repo.getPrgList().size());

        assertSame(state, repo.getPrgList().get(0));
    }

    @Test
    void testSetPrgList() {

        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        IRepository repo = new Repository(first);

        repo.setPrgList(List.of(first, second));

        assertEquals(2, repo.getPrgList().size());

        assertSame(first, repo.getPrgList().get(0));
        assertSame(second, repo.getPrgList().get(1));
    }

    @Test
    void testGetPrgListReturnsCopy() {

        PrgState state = PrgState.of(new NopStmt());

        IRepository repo = new Repository(state);

        List<PrgState> programs = repo.getPrgList();

        programs.clear();

        assertEquals(1, repo.getPrgList().size());
    }

    @Test
    void testSetPrgListCreatesCopy() {

        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        IRepository repo = new Repository(first);

        List<PrgState> programs = new ArrayList<>();

        programs.add(first);
        programs.add(second);

        repo.setPrgList(programs);

        programs.clear();

        assertEquals(2, repo.getPrgList().size());
    }

    @Test
    void testLogSpecificProgramState() throws Exception {

        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        Path logFile = dir.resolve("log.txt");

        IRepository repo = new Repository(
                first,
                logFile.toString()
        );

        repo.setPrgList(List.of(first, second));

        repo.logPrgStateExec(second);

        String content = Files.readString(logFile);

        assertTrue(content.startsWith(
                "Id: " + second.getId() + "\n"
        ));

        assertTrue(content.contains("ExeStack:"));
        assertTrue(content.contains("SymTable:"));
        assertTrue(content.contains("Out:"));
        assertTrue(content.contains("FileTable:"));
        assertTrue(content.contains("Heap:"));
    }

    @Test
    void testLogMultipleProgramStates() throws Exception {

        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        Path logFile = dir.resolve("log.txt");

        IRepository repo = new Repository(
                first,
                logFile.toString()
        );

        repo.setPrgList(List.of(first, second));

        repo.logPrgStateExec(first);
        repo.logPrgStateExec(second);

        String content = Files.readString(logFile);

        assertTrue(content.contains(
                "Id: " + first.getId() + "\n"
        ));

        assertTrue(content.contains(
                "Id: " + second.getId() + "\n"
        ));
    }
}