package pl.lodz.p;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SudokuVerifierTest {

    private SudokuBoard board;

    @BeforeEach
    void setUp() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        board = new SudokuBoard(solver);
        board.solveGame();
    }

    @Test
    void solvedBoardShouldBeValid() {
        assertTrue(board.isBoardValid(), "Solved board should be valid");
    }

    @Test
    void boardWithDuplicateShouldBeInvalid() {
        board.set(0, 0, board.get(0, 1)); // create duplicate in row
        assertFalse(board.isBoardValid(), "Board with duplicate should be invalid");
    }
}
