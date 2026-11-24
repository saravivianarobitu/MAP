package interpreter.controller;

import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class GarbageCollectorTest {

    // Symbol table and heap from the garbage collector example
    private final List<IValue> symTable = List.of(
            new RefValue(3, new IntType()),
            new RefValue(2, new RefType(new IntType()))
    );

    private final Map<Integer, IValue> heap = Map.of(
            1, new IntValue(20),
            2, new RefValue(1, new IntType()),
            3, new IntValue(30),
            4, new IntValue(7)
    );

    // Tests extracting references from the symbol table
    @Test
    void testGetAddrFromSymTable() {

        Set<Integer> addresses =
                GarbageCollector.getAddrFromSymTable(symTable);

        assertEquals(Set.of(2, 3), addresses);
    }

    // Shows that the unsafe collector removes a reachable location
    @Test
    void testUnsafeGarbageCollector() {

        Set<Integer> roots =
                GarbageCollector.getAddrFromSymTable(symTable);

        Map<Integer, IValue> result =
                GarbageCollector.unsafeGarbageCollector(roots, heap);

        assertEquals(Set.of(2, 3), result.keySet());
        assertFalse(result.containsKey(1));
    }

    // Tests finding nested references
    @Test
    void testReachableAddresses() {

        Set<Integer> roots =
                GarbageCollector.getAddrFromSymTable(symTable);

        Set<Integer> reachable =
                GarbageCollector.reachableAddresses(roots, heap);

        assertEquals(Set.of(1, 2, 3), reachable);
    }

    // Tests that reachable locations are kept
    @Test
    void testSafeGarbageCollector() {

        Set<Integer> roots =
                GarbageCollector.getAddrFromSymTable(symTable);

        Map<Integer, IValue> result =
                GarbageCollector.safeGarbageCollector(roots, heap);

        assertEquals(Set.of(1, 2, 3), result.keySet());

        assertTrue(result.containsKey(1));
        assertFalse(result.containsKey(4));
    }

    // Tests a heap without any references
    @Test
    void testNoReferences() {

        Map<Integer, IValue> result =
                GarbageCollector.safeGarbageCollector(Set.of(), heap);

        assertTrue(result.isEmpty());
    }

    // Tests the example from Lab8
    @Test
    void testLab8Example() {

        Map<Integer, IValue> testHeap = Map.of(
                1, new IntValue(7),
                2, new IntValue(8),
                3, new RefValue(2, new IntType()),
                4, new RefValue(1, new IntType()),
                5, new RefValue(4, new RefType(new IntType()))
        );

        Map<Integer, IValue> result =
                GarbageCollector.safeGarbageCollector(
                        Set.of(3, 0), testHeap
                );

        assertEquals(Set.of(2, 3), result.keySet());
    }
}