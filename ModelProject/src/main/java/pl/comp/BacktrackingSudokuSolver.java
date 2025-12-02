package pl.comp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.exceptions.SudokuBoardException;
import pl.comp.exceptions.SudokuSolverException;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BacktrackingSudokuSolver implements SudokuSolver, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final Logger logger = LoggerFactory.getLogger(BacktrackingSudokuSolver.class);

    public BacktrackingSudokuSolver() {

    }

    @Override
    public void solve(SudokuBoard board) throws SudokuSolverException {
        try {
            if (!fill(board, 0)) {
                String msg = LocaleManager.getMessage("error.solver.noSolution");
                logger.warn(msg);
                throw new SudokuSolverException("error.solver.noSolution");
            }
        } catch (SudokuBoardException e) {
            String msg = LocaleManager.getMessage("error.board.invalid");
            logger.error(msg, e);
            throw new SudokuSolverException("error.board.invalid", e);
        } catch (Exception e) {
            String msg = LocaleManager.getMessage("error.solver.failure");
            logger.error(msg, e);
            throw new SudokuSolverException("error.solver.failure", e);
        }
    }

    private boolean fill(SudokuBoard board, int index) throws SudokuBoardException {
        if (index == 81) {
            return true;
        }

        int row = index / 9;
        int col = index % 9;

        List<Integer> numbers = new ArrayList<>(Arrays.asList(1,2,3,4,5,6,7,8,9));
        Collections.shuffle(numbers);

        for (int num : numbers) {
            try {
                if (board.isValid(row, col, num)) {
                    board.set(row, col, num);
                    if (fill(board, index + 1)) {
                        return true;
                    }
                    board.set(row, col, 0);
                }
            } catch (Exception e) {
                String msg = LocaleManager.getMessage("error.board.invalid")
                        + " (" + row + "," + col + " -> " + num + ")";
                logger.error(msg, e);
                throw new SudokuBoardException("error.board.invalid", e);
            }
        }

        return false;
    }
}
