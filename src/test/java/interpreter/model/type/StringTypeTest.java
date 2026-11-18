package interpreter.model.type;

import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StringTypeTest {

    // Test if the default value of StringType is an empty string.
    @Test
    void defaultValueIsEmptyString() {

        // Create a StringType and check if its default value is StringValue("").
        assertEquals(new StringValue(""), new StringType().defaultValue());
    }

    // Test if two StringValue objects with the same text are equal.
    @Test
    void equalStringValuesHaveEqualHashCodes() {

        // Create two different objects containing the same text.
        StringValue first = new StringValue("hello");
        StringValue second = new StringValue("hello");

        // Check if both objects are considered equal.
        assertEquals(first, second);

        // Equal objects must have the same hashCode.

        assertEquals(first.hashCode(), second.hashCode());

        // Check if getType() correctly returns StringType.
        assertEquals(new StringType(), first.getType());
    }
}