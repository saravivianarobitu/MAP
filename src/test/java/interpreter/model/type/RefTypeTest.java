package interpreter.model.type;

import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RefTypeTest {

    @Test
    void defaultValueIsNullReference() {
        RefType type = new RefType(new IntType());

        assertEquals(
                new RefValue(0, new IntType()),
                type.defaultValue()
        );
    }

    @Test
    void nestedReferenceTypesAreEqual() {
        RefType first = new RefType(
                new RefType(new IntType())
        );

        RefType second = new RefType(
                new RefType(new IntType())
        );

        assertEquals(first, second);
    }

    @Test
    void differentReferenceTypesAreNotEqual() {
        RefType first = new RefType(new IntType());

        RefType second = new RefType(
                new RefType(new IntType())
        );

        assertNotEquals(first, second);
    }
}