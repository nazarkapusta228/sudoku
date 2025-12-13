package pl.comp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.exceptions.GameException;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * A Sudoku solver implementation using the classic backtracking algorithm.
 * The algorithm tries to fill the Sudoku board recursively, testing all
 * possible numbers (1–9) in a randomized order for each empty cell until
 * the whole board is valid and completely filled.
 */
public class BacktrackingSudokuSolver implements SudokuSolver, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final Logger logger = LoggerFactory.getLogger(BacktrackingSudokuSolver.class);

    @Override
    public void solve(SudokuBoard board) {
        logger.info("Starting to solve Sudoku board");

        try {
            boolean solved = fill(board, 0);
            if (solved) {
                logger.info("Sudoku board solved successfully");
            } else {
                logger.warn("Failed to solve Sudoku board");
                throw new GameException("sudoku.board.invalid");
            }
        } catch (Exception ex) {
            throw new GameException("sudoku.board.invalid", ex);
        }
    }

    private boolean fill(SudokuBoard board, int index) {
        if (index == 81) {
            return true;
        }

        int row = index / 9;
        int col = index % 9;

        List<Integer> numbers = new ArrayList<>(Arrays.asList(1,2,3,4,5,6,7,8,9));
        Collections.shuffle(numbers);

        for (int num : numbers) {
            if (board.isValid(row, col, num)) {
                board.set(row, col, num);
                if (fill(board, index + 1)) {
                    return true;
                }
                board.set(row, col, 0);
            }
        }

        return false;
    }

}
