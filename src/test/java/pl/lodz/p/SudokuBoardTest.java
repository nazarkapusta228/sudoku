package pl.lodz.p;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SudokuBoardTest {

    @Test
    public void testSolveGameGeneratesValidBoard() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();

        // check all rows for duplicates and valid numbers
        for (int row = 0; row < 9; row++) {
            List<Integer> numbers = new ArrayList<>();
            for (int col = 0; col < 9; col++) {
                int num = board.getValue(row, col);
                assertTrue(num >= 1 && num <= 9, "Number has to be between 1 and 9");
                assertFalse(numbers.contains(num), "The number is not unique in row");
                numbers.add(num);
            }
        }

        // check all columns for duplicates
        for (int col = 0; col < 9; col++) {
            List<Integer> numbers = new ArrayList<>();
            for (int row = 0; row < 9; row++) {
                int num = board.getValue(row, col);
                assertFalse(numbers.contains(num), "The number is not unique in column");
                numbers.add(num);
            }
        }

        // check all 3x3 blocks for duplicates
        for (int startRow = 0; startRow < 9; startRow += 3) {
            for (int startCol = 0; startCol < 9; startCol += 3) {
                List<Integer> numbers = new ArrayList<>();
                for (int r = startRow; r < startRow + 3; r++) {
                    for (int c = startCol; c < startCol + 3; c++) {
                        int num = board.getValue(r, c);
                        assertFalse(numbers.contains(num), "The number is not unique in 3x3 block");
                        numbers.add(num);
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
                if (board1.getValue(row, col) != board2.getValue(row, col)) {
                    different = true;
                    break;
                }
            }
        }

        assertTrue(different, "Two boards were not unique");
    }

    @Test
    public void testSetValueAndGetValue() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        board.setValue(0, 0, 5);
        assertEquals(5, board.getValue(0, 0));

        board.setValue(8, 8, 9);
        assertEquals(9, board.getValue(8, 8));
    }

    @Test
    public void testSetValueThrowsExceptionForInvalidIndices() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        assertThrows(IllegalArgumentException.class, () -> board.setValue(-1, 0, 5));
        assertThrows(IllegalArgumentException.class, () -> board.setValue(9, 0, 5));
        assertThrows(IllegalArgumentException.class, () -> board.setValue(0, 9, 5));
        assertThrows(IllegalArgumentException.class, () -> board.setValue(0, -1, 5));
        assertThrows(IllegalArgumentException.class, () -> board.setValue(0, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> board.setValue(0, 0, -1));
    }

    @Test
    public void testGetValueThrowsExceptionForInvalidIndices() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        assertThrows(IllegalArgumentException.class, () -> board.getValue(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> board.getValue(9, 0));
        assertThrows(IllegalArgumentException.class, () -> board.getValue(0, 9));
        assertThrows(IllegalArgumentException.class, () -> board.getValue(0, -1));
    }

    @Test
    public void testIsValid() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        board.setValue(0, 0, 5);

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
        assertTrue(board.checkBoard(), "Solved board should be valid");

        board.setValue(0, 0, board.getValue(0, 1));
        assertFalse(board.checkBoard(), "Board with duplicates should be invalid");
    }
}