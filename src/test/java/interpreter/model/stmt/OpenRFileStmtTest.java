package interpreter.model.stmt;

import interpreter.exceptions.MyException;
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

public class OpenRFileStmtTest {

    @TempDir
    Path dir;

    @Test
    void testOpenFile() throws Exception {

        Path file = dir.resolve("test.in");
        Files.writeString(file, "15\n50\n");

        PrgState state = PrgState.of(new NopStmt());

        var exp = new ValueExp(
                new StringValue(file.toString())
        );

        new OpenRFileStmt(exp).execute(state);

        var fileName = new StringValue(file.toString());

        assertTrue(state.getFileTable().isDefined(fileName));

        // Închidem fișierul pentru a elibera resursele.
        state.getFileTable().lookup(fileName).close();
    }

    @Test
    void testOpenNonString() {

        PrgState state = PrgState.of(new NopStmt());

        var exp = new ValueExp(new IntValue(10));

        assertThrows(
                StatementException.class,
                () -> new OpenRFileStmt(exp).execute(state)
        );
    }

    @Test
    void testOpenMissingFile() {

        PrgState state = PrgState.of(new NopStmt());

        var exp = new ValueExp(
                new StringValue(
                        dir.resolve("missing.in").toString()
                )
        );

        assertThrows(
                StatementException.class,
                () -> new OpenRFileStmt(exp).execute(state)
        );
    }
}