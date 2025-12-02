package pl.comp;

import org.junit.jupiter.api.Test;
import pl.comp.exceptions.SudokuBoardException;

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
    public void testCheckBoard() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        board.solveGame();
        assertTrue(board.isBoardValid(), "Solved board should be valid");

        board.set(0, 0, board.get(0, 1));
        assertFalse(board.isBoardValid(), "Board with duplicates should be invalid");
    }




    @Test
    void cloneShouldCreateDeepCopy() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard original = new SudokuBoard(solver);
        original.solveGame();

        SudokuBoard clone = original.clone();

        assertNotSame(original, clone);

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                assertEquals(original.get(row, col), clone.get(row, col));
            }
        }

        clone.set(0, 0, (original.get(0, 0) % 9) + 1);
        assertNotEquals(original.get(0, 0), clone.get(0, 0));
    }
}
