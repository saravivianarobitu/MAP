package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class MyHeapTest {

    @Test
    void testAllocate() throws ADTException {
        IHeap heap = new MyHeap();

        int address1 = heap.allocate(new IntValue(20));
        int address2 = heap.allocate(new IntValue(30));
        int address3 = heap.allocate(new IntValue(40));

        assertEquals(1, address1);
        assertEquals(2, address2);
        assertEquals(3, address3);

        assertEquals(new IntValue(20), heap.get(1));
        assertEquals(new IntValue(30), heap.get(2));
        assertEquals(new IntValue(40), heap.get(3));
    }

    @Test
    void testUpdate() throws ADTException {
        IHeap heap = new MyHeap();

        heap.allocate(new IntValue(20));
        heap.update(1, new IntValue(50));

        assertEquals(new IntValue(50), heap.get(1));
    }

    @Test
    void testMissingAddress() {
        IHeap heap = new MyHeap();

        assertThrows(ADTException.class, () -> heap.get(5));
        assertThrows(ADTException.class,
                () -> heap.update(5, new IntValue(10)));
    }

    @Test
    void testIsDefined() {
        IHeap heap = new MyHeap();

        heap.allocate(new IntValue(20));

        assertTrue(heap.isDefined(1));
        assertFalse(heap.isDefined(2));
    }

    @Test
    void testGetContent() {
        IHeap heap = new MyHeap();

        heap.allocate(new IntValue(20));

        Map<Integer, interpreter.model.value.IValue> content =
                heap.getContent();

        assertEquals(new IntValue(20), content.get(1));

        assertThrows(UnsupportedOperationException.class,
                () -> content.put(2, new IntValue(30)));
    }

    @Test
    void testSetContent() throws ADTException {
        IHeap heap = new MyHeap();

        heap.allocate(new IntValue(20));
        heap.allocate(new IntValue(30));

        heap.setContent(Map.of(2, new IntValue(30)));

        assertFalse(heap.isDefined(1));
        assertTrue(heap.isDefined(2));

        assertEquals(new IntValue(30), heap.get(2));
    }

    @Test
    void testAddressesAreNotReused() {
        IHeap heap = new MyHeap();

        heap.allocate(new IntValue(20));
        heap.allocate(new IntValue(30));

        heap.setContent(Map.of());

        int address = heap.allocate(new IntValue(50));

        assertEquals(3, address);
    }
}