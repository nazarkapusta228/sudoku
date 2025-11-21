package pl.lodz.p;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class SudokuBoardTest {

    @Test
    public void testSolveGameGeneratesValidBoard() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();

        // check all rows for duplicates and valid numbers
        for (int row = 0; row < 9; row++) {
            Set<Integer> numbers = new HashSet<>();
            for (int col = 0; col < 9; col++) {
                int num = board.get(row, col);
                assertTrue(num >= 1 && num <= 9, "Number has to be between 1 and 9");
                assertTrue(numbers.add(num), "The number is not unique in row");
            }
        }

        // check all columns for duplicates
        for (int col = 0; col < 9; col++) {
            Set<Integer> numbers = new HashSet<>();
            for (int row = 0; row < 9; row++) {
                int num = board.get(row, col);
                assertTrue(numbers.add(num), "The number is not unique in column");
            }
        }

        // check all 3x3 blocks for duplicates
        for (int startRow = 0; startRow < 9; startRow += 3) {
            for (int startCol = 0; startCol < 9; startCol += 3) {
                Set<Integer> numbers = new HashSet<>();
                for (int r = startRow; r < startRow + 3; r++) {
                    for (int c = startCol; c < startCol + 3; c++) {
                        int num = board.get(r, c);
                        assertTrue(numbers.add(num), "The number is not unique in 3x3 block");
                    }
                }
            }
        }
    }

    @Test
    public void testSolveGameGeneratesUniqueBoards() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board1 = new SudokuBoard(solver);
        SudokuBoard board2 = new SudokuBoard(solver);

        board1.solveGame();
        board2.solveGame();

        // check that two boards are not identical
        boolean different = false;
        for (int row = 0; row < 9 && !different; row++) {
            for (int col = 0; col < 9; col++) {
                if (board1.get(row, col) != board2.get(row, col)) {
                    different = true;
                    break;
                }
            }
        }

        assertTrue(different, "Two boards were not unique");
    }

    @Test
    public void testSetAndGet() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        board.set(0, 0, 5);
        assertEquals(5, board.get(0, 0));

        board.set(8, 8, 9);
        assertEquals(9, board.get(8, 8));
    }

    @Test
    public void testSetThrowsExceptionForInvalidIndices() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        assertThrows(IllegalArgumentException.class, () -> board.set(-1, 0, 5));
        assertThrows(IllegalArgumentException.class, () -> board.set(9, 0, 5));
        assertThrows(IllegalArgumentException.class, () -> board.set(0, 9, 5));
        assertThrows(IllegalArgumentException.class, () -> board.set(0, -1, 5));
        assertThrows(IllegalArgumentException.class, () -> board.set(0, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> board.set(0, 0, -1));
    }

    @Test
    public void testGetThrowsExceptionForInvalidIndices() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        assertThrows(IllegalArgumentException.class, () -> board.get(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> board.get(9, 0));
        assertThrows(IllegalArgumentException.class, () -> board.get(0, 9));
        assertThrows(IllegalArgumentException.class, () -> board.get(0, -1));
    }

    @Test
    public void testIsValid() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        board.set(0, 0, 5);

        assertFalse(board.isValid(0, 1, 5));
        assertFalse(board.isValid(1, 0, 5));
        assertFalse(board.isValid(1, 1, 5));
        assertTrue(board.isValid(0, 1, 3));
    }

    @Test
    public void testIsValidThrowsExceptionForInvalidInput() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        assertThrows(IllegalArgumentException.class, () -> board.isValid(-1, 0, 5));
        assertThrows(IllegalArgumentException.class, () -> board.isValid(9, 0, 5));
        assertThrows(IllegalArgumentException.class, () -> board.isValid(0, 9, 5));
        assertThrows(IllegalArgumentException.class, () -> board.isValid(0, -1, 5));
        assertThrows(IllegalArgumentException.class, () -> board.isValid(0, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> board.isValid(0, 0, 10));
    }

    @Test
    public void testCheckBoard() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        board.solveGame();
        assertTrue(board.isBoardValid(), "Solved board should be valid");

        board.set(0, 0, board.get(0, 1));
        assertFalse(board.isBoardValid(), "Board with duplicates should be invalid");
    }

    @Test
    public void testSetFieldValueThrowsExceptionForInvalidInput() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        assertThrows(IllegalArgumentException.class, () -> board.set(0, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> board.set(0, 0, 10));
    }

    @Test
    public void testGetRowReturnProperObjects() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        assertNotNull(board.getRow(0));

        assertThrows(IllegalArgumentException.class, () -> board.getRow(9));
        assertThrows(IllegalArgumentException.class, () -> board.getRow(-1));
    }

    @Test
    public void testGetColumnReturnProperObjects() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        assertNotNull(board.getColumn(0));

        assertThrows(IllegalArgumentException.class, () -> board.getColumn(9));
        assertThrows(IllegalArgumentException.class, () -> board.getColumn(-1));
    }

    @Test
    public void testGetBoxReturnProperObjects() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        assertNotNull(board.getBox(0, 0));

        assertThrows(IllegalArgumentException.class, () -> board.getBox(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> board.getBox(9, 0));
        assertThrows(IllegalArgumentException.class, () -> board.getBox(0, -1));
        assertThrows(IllegalArgumentException.class, () -> board.getBox(0, 9));
    }

    @Test
    void checkBoardReturnsFalseForRowDuplicate() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();

        int value = board.get(8, 4);
        board.set(7, 4, value);

        assertFalse(board.isBoardValid());
    }

    @Test
    void checkBoardReturnsFalseForColumnDuplicate() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();

        int value = board.get(3, 6);
        board.set(3, 7, value);

        assertFalse(board.isBoardValid());
    }

    @Test
    void checkBoardReturnsFalseForBoxDuplicate() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();

        int value = board.get(2, 3);
        board.set(2, 4, value);

        assertFalse(board.isBoardValid());
    }

    @Test
    void checkBoardReturnsTrueForValidBoard() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();
        assertTrue(board.isBoardValid(), "Solved board should be valid");
    }

    @Test
    void testEqualsHashCodeToString() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board1 = new SudokuBoard(solver);
        SudokuBoard board2 = new SudokuBoard(solver);

        board1.solveGame();
        board2.solveGame();

        assertNotEquals(board1, board2);
        assertNotEquals(board1.hashCode(), board2.hashCode());

        // equals for itself
        assertEquals(board1, board1);
        assertEquals(board1.hashCode(), board1.hashCode());

        // equals for null and for another type
        assertNotEquals(null, board1);
        assertNotEquals("some string", board1);

        // toString is not empty and contains "board"
        String str = board1.toString();
        assertNotNull(str);
        assertTrue(str.contains("board"));
    }

    @Test
    void cloneShouldCreateDeepCopy() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard original = new SudokuBoard(solver);
        original.solveGame();

        SudokuBoard clone = original.clone();

        // clone is not the same object
        assertNotSame(original, clone);

        // clone has the same value
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                assertEquals(original.get(row, col), clone.get(row, col));
            }
        }

        // changes in clone don`t impact on original
        clone.set(0, 0, (original.get(0, 0) % 9) + 1);
        assertNotEquals(original.get(0, 0), clone.get(0, 0));
    }
}
