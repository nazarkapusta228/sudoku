package pl.comp;

import org.junit.jupiter.api.Test;
import pl.comp.exceptions.ValidationException;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SudokuBoardTest {

    @Test
    void solveGame_shouldGenerateValidBoard() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();

        assertTrue(board.isBoardValid(), "Solved board should be valid");

        // Check rows
        for (int row = 0; row < 9; row++) {
            Set<Integer> numbers = new HashSet<>();
            for (int col = 0; col < 9; col++) {
                int val = board.get(row, col);
                assertTrue(val >= 1 && val <= 9);
                assertTrue(numbers.add(val));
            }
        }

        // Check columns
        for (int col = 0; col < 9; col++) {
            Set<Integer> numbers = new HashSet<>();
            for (int row = 0; row < 9; row++) {
                int val = board.get(row, col);
                assertTrue(numbers.add(val));
            }
        }

        // Check 3x3 boxes
        for (int boxRow = 0; boxRow < 9; boxRow += 3) {
            for (int boxCol = 0; boxCol < 9; boxCol += 3) {
                Set<Integer> numbers = new HashSet<>();
                for (int r = boxRow; r < boxRow + 3; r++) {
                    for (int c = boxCol; c < boxCol + 3; c++) {
                        int val = board.get(r, c);
                        assertTrue(numbers.add(val));
                    }
                }
            }
        }
    }

    @Test
    void setGet_shouldWorkCorrectly() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        board.set(0, 0, 5);
        assertEquals(5, board.get(0, 0));

        board.set(8, 8, 9);
        assertEquals(9, board.get(8, 8));
    }

    @Test
    void set_invalidInput_shouldThrowValidationException() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        assertThrows(ValidationException.class, () -> board.set(-1, 0, 5));
        assertThrows(ValidationException.class, () -> board.set(0, 9, 5));
        assertThrows(ValidationException.class, () -> board.set(0, 0, 10));
        assertThrows(ValidationException.class, () -> board.set(0, 0, -1));
    }

    @Test
    void get_invalidInput_shouldThrowValidationException() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        assertThrows(ValidationException.class, () -> board.get(-1, 0));
        assertThrows(ValidationException.class, () -> board.get(0, 9));
    }

    @Test
    void isValid_shouldDetectConflicts() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        board.set(0, 0, 5);
        assertFalse(board.isValid(0, 1, 5));
        assertFalse(board.isValid(1, 0, 5));
        assertTrue(board.isValid(0, 1, 3));
    }

    @Test
    void isValid_invalidInput_shouldThrowValidationException() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        assertThrows(ValidationException.class, () -> board.isValid(-1, 0, 5));
        assertThrows(ValidationException.class, () -> board.isValid(0, 0, -1));
        assertThrows(ValidationException.class, () -> board.isValid(0, 0, 10));
    }

    @Test
    void isBoardValid_shouldDetectDuplicates() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        // початкова валідна дошка
        board.solveGame();
        assertTrue(board.isBoardValid());

        // Row duplicate
        int val = board.get(0, 0);
        board.set(0, 1, val);
        assertFalse(board.isBoardValid(), "Row duplicate should make board invalid");

        // Column duplicate
        board = new SudokuBoard(solver);
        board.solveGame();
        val = board.get(0, 0);
        board.set(1, 0, val);
        assertFalse(board.isBoardValid(), "Column duplicate should make board invalid");

        // Box duplicate
        board = new SudokuBoard(solver);
        board.solveGame();
        val = board.get(0, 0);
        board.set(1, 1, val);
        assertFalse(board.isBoardValid(), "Box duplicate should make board invalid");
    }



    @Test
    void getRowColumnBox_shouldReturnProperObjects() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        assertNotNull(board.getRow(0));
        assertNotNull(board.getColumn(0));
        assertNotNull(board.getBox(0, 0));

        assertThrows(ValidationException.class, () -> board.getRow(9));
        assertThrows(ValidationException.class, () -> board.getColumn(-1));
        assertThrows(ValidationException.class, () -> board.getBox(0, 9));
    }

    @Test
    void clone_shouldCreateDeepCopy() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard original = new SudokuBoard(solver);
        original.solveGame();

        SudokuBoard copy = original.clone();
        assertNotSame(original, copy);

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                assertEquals(original.get(r, c), copy.get(r, c));
            }
        }

        copy.set(0, 0, (original.get(0, 0) % 9) + 1);
        assertNotEquals(original.get(0, 0), copy.get(0, 0));
    }

    @Test
    void equalsHashCodeToString_shouldBehaveCorrectly() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board1 = new SudokuBoard(solver);
        SudokuBoard board2 = new SudokuBoard(solver);

        board1.solveGame();
        board2.solveGame();

        assertEquals(board1, board1);
        assertNotEquals(board1, board2);
        assertNotEquals(board1, null);
        assertNotEquals(board1, "string");

        assertEquals(board1.hashCode(), board1.hashCode());
        assertNotEquals(board1.hashCode(), board2.hashCode());

        String str = board1.toString();
        assertNotNull(str);
        assertTrue(str.contains("board"));
    }
}
