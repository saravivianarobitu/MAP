package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyListTest {

    @Test
    void testAddAndGet() throws ADTException {
        IList<Integer> list = new MyList<>();

        list.add(10);
        list.add(20);

        assertEquals(10, list.get(0));
        assertEquals(20, list.get(1));
    }

    @Test
    void testSize() {
        IList<Integer> list = new MyList<>();

        list.add(10);
        list.add(20);

        assertEquals(2, list.size());
    }

    @Test
    void testInvalidIndex() {
        IList<Integer> list = new MyList<>();

        list.add(10);

        assertThrows(ADTException.class, () -> list.get(5));
        assertThrows(ADTException.class, () -> list.get(-1));
    }
}