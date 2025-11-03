package pl.lodz.p;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SudokuFieldTest {

    @Test
    public void testDefaultValueIsZero() {
        SudokuField field = new SudokuField();
        assertEquals(0, field.getFieldValue());
    }

    @Test
    public void testSetAndGetValue() {
        SudokuField field = new SudokuField();
        field.setFieldValue(5);
        assertEquals(5, field.getFieldValue());
    }

    @Test
    public void testSetInvalidValueThrowsException() {
        SudokuField field = new SudokuField();

        assertThrows(IllegalArgumentException.class, () -> field.setFieldValue(-1));
        assertThrows(IllegalArgumentException.class, () -> field.setFieldValue(10));
    }
}
