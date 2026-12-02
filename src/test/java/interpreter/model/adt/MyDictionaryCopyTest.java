package interpreter.model.adt;

import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

public class MyDictionaryCopyTest {

    @Test
    void testCopyContainsSameEntries() {

        IDictionary<String, Integer> original = new MyDictionary<>();

        original.put("a", 10);
        original.put("b", 20);

        IDictionary<String, Integer> copy = original.copy();

        assertEquals(original.toMap(), copy.toMap());

        assertNotSame(original, copy);
    }

    @Test
    void testCopyIsIndependent() throws Exception {

        IDictionary<String, Integer> original = new MyDictionary<>();

        original.put("v", 10);

        IDictionary<String, Integer> copy = original.copy();

        copy.update("v", 32);

        assertEquals(10, original.lookup("v"));
        assertEquals(32, copy.lookup("v"));
    }

    @Test
    void testAddingToCopyDoesNotChangeOriginal() {

        IDictionary<String, Integer> original = new MyDictionary<>();

        original.put("a", 10);

        IDictionary<String, Integer> copy = original.copy();

        copy.put("b", 20);

        assertFalse(original.isDefined("b"));
        assertTrue(copy.isDefined("b"));
    }

    @Test
    void testRemovingFromCopyDoesNotChangeOriginal() throws Exception {

        IDictionary<String, Integer> original = new MyDictionary<>();

        original.put("a", 10);

        IDictionary<String, Integer> copy = original.copy();

        copy.remove("a");

        assertTrue(original.isDefined("a"));
        assertFalse(copy.isDefined("a"));
    }

    @Test
    void testConcurrentPut() throws Exception {

        IDictionary<Integer, Integer> dictionary = new MyDictionary<>();

        int numberOfEntries = 10_000;

        try (var executor = Executors.newFixedThreadPool(8)) {

            for (int i = 0; i < numberOfEntries; i++) {

                int value = i;

                executor.submit(
                        () -> dictionary.put(value, value)
                );
            }
        }

        assertEquals(numberOfEntries, dictionary.toMap().size());
    }
}