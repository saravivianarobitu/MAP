package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyDictionaryTest {

    @Test
    void testPutAndLookup() throws ADTException {
        IDictionary<String, Integer> dict = new MyDictionary<>();

        dict.put("a", 10);

        assertEquals(10, dict.lookup("a"));
    }

    @Test
    void testUpdate() throws ADTException {
        IDictionary<String, Integer> dict = new MyDictionary<>();

        dict.put("a", 10);
        dict.update("a", 20);

        assertEquals(20, dict.lookup("a"));
    }

    @Test
    void testMissingKey() {
        IDictionary<String, Integer> dict = new MyDictionary<>();

        assertThrows(ADTException.class, () -> dict.lookup("a"));
    }

    @Test
    void testIsDefined() {
        IDictionary<String, Integer> dict = new MyDictionary<>();

        dict.put("a", 10);

        assertTrue(dict.isDefined("a"));
        assertFalse(dict.isDefined("b"));
    }

    @Test
    void testUpdateMissingKey() {
        IDictionary<String, Integer> dict = new MyDictionary<>();

        assertThrows(ADTException.class, () -> dict.update("a", 20));
    }


    @Test
    void testRemove() throws ADTException {

        IDictionary<String, Integer> dict = new MyDictionary<>();

        dict.put("a", 10);

        dict.remove("a");

        assertFalse(dict.isDefined("a"));
    }

    @Test
    void testRemoveMissingKey() {

        IDictionary<String, Integer> dict = new MyDictionary<>();

        assertThrows(
                ADTException.class,
                () -> dict.remove("a")
        );
    }

    @Test
    void testToMap() {

        IDictionary<String, Integer> dict = new MyDictionary<>();

        dict.put("a", 10);

        var map = dict.toMap();

        assertEquals(10, map.get("a"));

        assertThrows(
                UnsupportedOperationException.class,
                () -> map.put("b", 20)
        );
    }

}