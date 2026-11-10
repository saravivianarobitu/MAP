package interpreter.model.stmt;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class ReadFileStmtTest {

    @TempDir
    Path dir;

    @Test
    void testReadNumbersAndEndOfFile() throws Exception {

        Path file = dir.resolve("test.in");
        Files.writeString(file, "15\n50\n");

        PrgState state = PrgState.of(new NopStmt());

        new VarDeclStmt("a", new IntType()).execute(state);

        var exp = new ValueExp(new StringValue(file.toString()));

        new OpenRFileStmt(exp).execute(state);

        try {
            new ReadFileStmt(exp, "a").execute(state);
            assertEquals(
                    new IntValue(15),
                    state.getSymTable().lookup("a")
            );

            new ReadFileStmt(exp, "a").execute(state);
            assertEquals(
                    new IntValue(50),
                    state.getSymTable().lookup("a")
            );

            new ReadFileStmt(exp, "a").execute(state);
            assertEquals(
                    new IntValue(0),
                    state.getSymTable().lookup("a")
            );

        } finally {
            state.getFileTable()
                    .lookup(new StringValue(file.toString()))
                    .close();
        }
    }

    @Test
    void testUndeclaredVariable() {

        PrgState state = PrgState.of(new NopStmt());

        var exp = new ValueExp(new StringValue("test.in"));

        assertThrows(
                StatementException.class,
                () -> new ReadFileStmt(exp, "a").execute(state)
        );
    }

    @Test
    void testWrongVariableType() throws Exception {

        PrgState state = PrgState.of(new NopStmt());

        new VarDeclStmt("a", new BoolType()).execute(state);

        var exp = new ValueExp(new StringValue("test.in"));

        assertThrows(
                StatementException.class,
                () -> new ReadFileStmt(exp, "a").execute(state)
        );
    }

    @Test
    void testFileNotOpen() throws Exception {

        PrgState state = PrgState.of(new NopStmt());

        new VarDeclStmt("a", new IntType()).execute(state);

        var exp = new ValueExp(new StringValue("test.in"));

        assertThrows(
                StatementException.class,
                () -> new ReadFileStmt(exp, "a").execute(state)
        );
    }

    @Test
    void testInvalidNumber() throws Exception {

        Path file = dir.resolve("invalid.in");
        Files.writeString(file, "abc\n");

        PrgState state = PrgState.of(new NopStmt());

        new VarDeclStmt("a", new IntType()).execute(state);

        var exp = new ValueExp(new StringValue(file.toString()));

        new OpenRFileStmt(exp).execute(state);

        try {
            assertThrows(
                    StatementException.class,
                    () -> new ReadFileStmt(exp, "a").execute(state)
            );
        } finally {
            state.getFileTable()
                    .lookup(new StringValue(file.toString()))
                    .close();
        }
    }
}