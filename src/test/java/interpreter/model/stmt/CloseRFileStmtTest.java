package interpreter.model.stmt;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class CloseRFileStmtTest {

    @TempDir
    Path dir;

    @Test
    void testCloseFile() throws Exception {

        Path file = dir.resolve("test.in");
        Files.writeString(file, "15\n50\n");

        PrgState state = PrgState.of(new NopStmt());

        var exp = new ValueExp(new StringValue(file.toString()));

        new OpenRFileStmt(exp).execute(state);

        assertTrue(
                state.getFileTable().isDefined(
                        new StringValue(file.toString())
                )
        );

        new CloseRFileStmt(exp).execute(state);

        assertFalse(
                state.getFileTable().isDefined(
                        new StringValue(file.toString())
                )
        );
    }

    @Test
    void testCloseFileNotOpen() {

        PrgState state = PrgState.of(new NopStmt());

        var exp = new ValueExp(
                new StringValue("missing.in")
        );

        assertThrows(
                StatementException.class,
                () -> new CloseRFileStmt(exp).execute(state)
        );
    }

    @Test
    void testCloseNonString() {

        PrgState state = PrgState.of(new NopStmt());

        var exp = new ValueExp(new IntValue(10));

        assertThrows(
                StatementException.class,
                () -> new CloseRFileStmt(exp).execute(state)
        );
    }
}