package pl.lodz.p;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SudokuAppTest {

    @Test
    void testMainDoesNotThrow() {
        assertDoesNotThrow(() -> SudokuApp.main(new String[]{}));
    }

    @Test
    void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("pl.lodz.p.SudokuApp"));
    }
}
