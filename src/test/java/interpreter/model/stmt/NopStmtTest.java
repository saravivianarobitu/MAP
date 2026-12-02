package interpreter.model.stmt;

import interpreter.model.PrgState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NopStmtTest {

    @Test
    void testNop() throws Exception {

        PrgState state = PrgState.of(new NopStmt());

        int stackSize = state.getExeStack().toList().size();

        var result = new NopStmt().execute(state);

        assertTrue(result.isEmpty());

        assertEquals(stackSize, state.getExeStack().toList().size());
        assertTrue(state.getSymTable().toMap().isEmpty());
        assertEquals(0, state.getOut().size());
    }
}