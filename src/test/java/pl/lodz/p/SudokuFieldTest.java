package pl.lodz.p;

import org.junit.jupiter.api.Test;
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
    void shouldThrowExceptionForInvalidValue() {
        SudokuField field = new SudokuField();
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> field.setFieldValue(-1)),
                () -> assertThrows(IllegalArgumentException.class, () -> field.setFieldValue(10))
        );
    }

    @Test
    void equalsShouldWorkCorrectly() {
        SudokuField field1 = new SudokuField();
        SudokuField field2 = new SudokuField();
        SudokuField field3 = new SudokuField();
        field3.setFieldValue(1);

        assertEquals(field1, field2);         // два об’єкти з однаковим значенням
        assertNotEquals(field1, field3);      // різні значення
        assertNotEquals(field1, null);        // null
        assertNotEquals(field1, "string");    // інший тип
        assertEquals(field1, field1);         // об’єкт рівний самому собі
    }

    @Test
    void hashCodeShouldBeConsistentWithEquals() {
        SudokuField field1 = new SudokuField();
        SudokuField field2 = new SudokuField();
        SudokuField field3 = new SudokuField();
        field3.setFieldValue(1);

        assertEquals(field1.hashCode(), field2.hashCode());  // рівні об’єкти => однаковий hashCode
        assertNotEquals(field1.hashCode(), field3.hashCode());// різні об’єкти => різні hashCode (можливо)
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
}
