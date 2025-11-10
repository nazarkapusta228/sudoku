package pl.lodz.p;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SudokuAppTest {

    @Test
    void testSudokuAppInstantiation() {
        // Простий тест на створення об'єкта
        SudokuApp app = new SudokuApp();
        assertNotNull(app);
    }

    @Test
    void testMainMethod() {
        // Перевіряємо що main метод можна викликати
        assertDoesNotThrow(() -> SudokuApp.main(new String[]{}));
    }
}