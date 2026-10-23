package interpreter.model.type;

import interpreter.model.value.IntValue;
import interpreter.model.value.BoolValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TypesTest {

    @Test
    void testDefaultValues() {
        assertEquals(new IntValue(0), new IntType().defaultValue());
        assertEquals(new BoolValue(false), new BoolType().defaultValue());
    }

    @Test
    void testTypeEquals() {
        assertEquals(new IntType(), new IntType());
        assertEquals(new BoolType(), new BoolType());
        assertNotEquals(new IntType(), new BoolType());
    }

    @Test
    void testValueTypes() {
        assertEquals(new IntType(), new IntValue(10).getType());
        assertEquals(new BoolType(), new BoolValue(true).getType());
    }
}