package pl.comp;

import org.junit.jupiter.api.Test;
import pl.comp.exceptions.ValidationException;

import static org.junit.jupiter.api.Assertions.*;

class SudokuFieldTest {

    @Test
    void defaultValueShouldBeZero() {
        assertEquals(0, new SudokuField().getFieldValue());
    }

    @Test
    void shouldSetAndGetValue() {
        SudokuField field = new SudokuField();
        field.setFieldValue(5);
        assertEquals(5, field.getFieldValue());
    }

    @Test
    void shouldThrowValidationExceptionForInvalidValue() {
        SudokuField field = new SudokuField();
        assertAll(
                () -> assertThrows(ValidationException.class, () -> field.setFieldValue(-1)),
                () -> assertThrows(ValidationException.class, () -> field.setFieldValue(10))
        );
    }

    @Test
    void equalsShouldWorkCorrectly() {
        SudokuField field1 = new SudokuField();
        SudokuField field2 = new SudokuField();
        SudokuField field3 = new SudokuField();
        field3.setFieldValue(1);

        assertEquals(field1, field2);
        assertNotEquals(field1, field3);
        assertNotEquals(null, field1);
        assertNotEquals("string", field1);
        assertEquals(field1, field1);
    }

    @Test
    void hashCodeShouldBeConsistentWithEquals() {
        SudokuField field1 = new SudokuField();
        SudokuField field2 = new SudokuField();
        SudokuField field3 = new SudokuField();
        field3.setFieldValue(1);

        assertEquals(field1.hashCode(), field2.hashCode());
        assertNotEquals(field1.hashCode(), field3.hashCode());
    }

    @Test
    void toStringShouldContainValue() {
        SudokuField field = new SudokuField();
        field.setFieldValue(5);
        String str = field.toString();
        assertTrue(str.contains("5"));
        assertTrue(str.contains("value"));
        assertTrue(str.contains("SudokuField"));
    }

    @Test
    void cloneShouldCreateDeepCopy() {
        SudokuField original = new SudokuField();
        original.setFieldValue(7);

        SudokuField clone = original.clone();

        assertEquals(original, clone);
        assertNotSame(original, clone);

        clone.setFieldValue(9);
        assertNotEquals(original.getFieldValue(), clone.getFieldValue());
    }

    @Test
    void compareToShouldWorkCorrectly() {
        SudokuField field1 = new SudokuField();
        SudokuField field2 = new SudokuField();

        field1.setFieldValue(3);
        field2.setFieldValue(5);

        assertTrue(field1.compareTo(field2) < 0);
        assertTrue(field2.compareTo(field1) > 0);
        assertEquals(0, field1.compareTo(field1));

        assertThrows(ValidationException.class, () -> field1.compareTo(null));
    }

}
