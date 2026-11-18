package interpreter.model;

import interpreter.model.stmt.NopStmt;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PrgStateHeapTest {

    // Checks if the heap is initialized
    @Test
    void testHeapExists() {
        PrgState state = PrgState.of(new NopStmt());

        assertNotNull(state.getHeap());
        assertTrue(state.getHeap().getContent().isEmpty());
    }

    // Checks if values are allocated correctly
    @Test
    void testHeapAllocation() throws Exception {
        PrgState state = PrgState.of(new NopStmt());

        int address = state.getHeap().allocate(new IntValue(20));

        assertEquals(1, address);
        assertEquals(new IntValue(20), state.getHeap().get(1));
    }

    // Checks if the heap appears in the log
    @Test
    void testHeapInLog() {
        PrgState state = PrgState.of(new NopStmt());

        state.getHeap().allocate(new IntValue(20));

        String log = state.toLogString();

        assertTrue(log.contains("Heap:"));
        assertTrue(log.contains("1 --> 20"));
    }

    // Checks if heap addresses are sorted
    @Test
    void testHeapAddressesAreSorted() {
        PrgState state = PrgState.of(new NopStmt());

        for (int i = 1; i <= 12; i++) {
            state.getHeap().allocate(new IntValue(i));
        }

        String log = state.toLogString();

        assertTrue(log.indexOf("2 --> 2") < log.indexOf("10 --> 10"));
    }
}