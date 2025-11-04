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
}
