package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class StatementOptionalTest {

    @TempDir
    Path dir;

    @Test
    void testBasicStatementsReturnEmptyOptional() throws Exception {

        PrgState state = PrgState.of(new NopStmt());

        assertTrue(new VarDeclStmt("v", new IntType())
                .execute(state).isEmpty());

        assertTrue(new AssignStmt("v", new ValueExp(new IntValue(10)))
                .execute(state).isEmpty());

        assertTrue(new PrintStmt(new ValueExp(new IntValue(10)))
                .execute(state).isEmpty());

        assertTrue(new NopStmt()
                .execute(state).isEmpty());

        assertTrue(new CompStmt(new NopStmt(), new NopStmt())
                .execute(state).isEmpty());

        assertTrue(new IfStmt(
                new ValueExp(new BoolValue(true)),
                new NopStmt(),
                new NopStmt()
        ).execute(state).isEmpty());

        assertTrue(new WhileStmt(
                new ValueExp(new BoolValue(false)),
                new NopStmt()
        ).execute(state).isEmpty());
    }

    @Test
    void testHeapStatementsReturnEmptyOptional() throws Exception {

        PrgState state = PrgState.of(new NopStmt());

        new VarDeclStmt("a", new RefType(new IntType()))
                .execute(state);

        assertTrue(new NewStmt("a", new ValueExp(new IntValue(20)))
                .execute(state).isEmpty());

        assertTrue(new WriteHeapStmt("a", new ValueExp(new IntValue(30)))
                .execute(state).isEmpty());
    }

    @Test
    void testFileStatementsReturnEmptyOptional() throws Exception {

        Path file = dir.resolve("test.in");

        Files.writeString(file, "15\n");

        PrgState state = PrgState.of(new NopStmt());

        new VarDeclStmt("v", new IntType()).execute(state);

        var exp = new ValueExp(new StringValue(file.toString()));

        assertTrue(new OpenRFileStmt(exp)
                .execute(state).isEmpty());

        try {
            assertTrue(new ReadFileStmt(exp, "v")
                    .execute(state).isEmpty());
        } finally {
            assertTrue(new CloseRFileStmt(exp)
                    .execute(state).isEmpty());
        }
    }
}