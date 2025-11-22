package pl.lodz.p;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

class DifficultyLevelTest {

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testEasyRemovesCorrectNumberOfFields() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        // Спочатку розв'язуємо гру, щоб отримати заповнену дошку
        board.solveGame();

        int filledBefore = countFilledFields(board);
        DifficultyLevel.EASY.removeFields(board);
        int emptyAfter = countEmptyFields(board);

        // Перевіряємо, що було видалено 20 полів
        assertEquals(20, filledBefore - (81 - emptyAfter));
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testMediumRemovesCorrectNumberOfFields() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();

        int filledBefore = countFilledFields(board);
        DifficultyLevel.MEDIUM.removeFields(board);
        int emptyAfter = countEmptyFields(board);

        assertEquals(40, filledBefore - (81 - emptyAfter));
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testHardRemovesCorrectNumberOfFields() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();

        int filledBefore = countFilledFields(board);
        DifficultyLevel.HARD.removeFields(board);
        int emptyAfter = countEmptyFields(board);

        assertEquals(60, filledBefore - (81 - emptyAfter));
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testValues() {
        DifficultyLevel[] levels = DifficultyLevel.values();
        assertEquals(3, levels.length);
        assertEquals(DifficultyLevel.EASY, levels[0]);
        assertEquals(DifficultyLevel.MEDIUM, levels[1]);
        assertEquals(DifficultyLevel.HARD, levels[2]);
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testValueOf() {
        assertEquals(DifficultyLevel.EASY, DifficultyLevel.valueOf("EASY"));
        assertEquals(DifficultyLevel.MEDIUM, DifficultyLevel.valueOf("MEDIUM"));
        assertEquals(DifficultyLevel.HARD, DifficultyLevel.valueOf("HARD"));
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testToString() {
        assertEquals("Easy", DifficultyLevel.EASY.toString());
        assertEquals("Medium", DifficultyLevel.MEDIUM.toString());
        assertEquals("Hard", DifficultyLevel.HARD.toString());
    }

    private int countEmptyFields(SudokuBoard board) {
        int count = 0;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board.get(i, j) == 0) {
                    count++;
                }
            }
        }
        return count;
    }

    private int countFilledFields(SudokuBoard board) {
        int count = 0;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board.get(i, j) != 0) {
                    count++;
                }
            }
        }
        return count;
    }
}