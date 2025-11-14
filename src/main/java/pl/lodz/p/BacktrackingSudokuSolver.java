package pl.lodz.p;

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

    @Override
    public void solve(SudokuBoard board) {
        fill(board, 0);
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
