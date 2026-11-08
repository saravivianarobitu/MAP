package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyStackTest {

    @Test
    void testPushAndPop() throws ADTException {
        IStack<Integer> stack = new MyStack<>();

        stack.push(10);
        stack.push(20);

        assertEquals(20, stack.pop());
        assertEquals(10, stack.pop());
    }

    @Test
    void testEmptyStack() {
        IStack<Integer> stack = new MyStack<>();

        assertTrue(stack.isEmpty());
        assertThrows(ADTException.class, stack::pop);
    }

    @Test
    void testToList() {

        IStack<Integer> stack = new MyStack<>();

        stack.push(10);
        stack.push(20);
        stack.push(30);

        var copy = stack.toList();

        assertEquals(
                java.util.List.of(30, 20, 10),
                copy
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> copy.add(40)
        );
    }
}