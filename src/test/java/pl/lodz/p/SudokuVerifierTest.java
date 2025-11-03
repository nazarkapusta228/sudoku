package pl.lodz.p;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SudokuVerifierTest {

    @Test
    public void testValidBoardReturnsTrue() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();

        assertTrue(board.isBoardValid(), "Solved board should be valid");
    }

    @Test
    public void testInvalidBoardReturnsFalse() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();

        board.set(0, 0, board.get(0, 1)); // duplikat

        assertFalse(board.isBoardValid(), "Board with duplicate should be invalid");
    }
}
