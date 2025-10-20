package pl.lodz.p;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A Sudoku solver implementation using the classic backtracking algorithm.
 * The algorithm tries to fill the Sudoku board recursively, testing all
 * possible numbers (1–9) in a randomized order for each empty cell until
 * the whole board is valid and completely filled.
 */
public class BacktrackingSudokuSolver implements SudokuSolver {

    /**
     * Solves the given Sudoku board using backtracking.
     * The result is written directly into the SudokuBoard instance.
     *
     * @param board The Sudoku board to solve.
     */
    @Override
    public void solve(SudokuBoard board) {
        fill(board, 0);
    }

    /**
     * Recursive helper method that attempts to fill the board starting from
     * the given cell index (0–80).
     *
     * @param board The Sudoku board being solved.
     * @param index Current cell index (0–80).
     * @return true if the board was successfully filled; false otherwise.
     */
    private boolean fill(SudokuBoard board, int index) {
        // Base case: all 81 cells have been successfully filled
        if (index == 81) {
            return true;
        }

        int row = index / 9;
        int col = index % 9;

        // Create a randomized list of numbers from 1 to 9
        List<Integer> numbers = new ArrayList<>();
        for (int n = 1; n <= 9; n++) {
            numbers.add(n);
        }
        Collections.shuffle(numbers);

        // Try each number in the current cell
        for (int num : numbers) {
            if (board.isValid(row, col, num)) {
                board.setValue(row, col, num);

                // Recursively fill the next cell
                if (fill(board, index + 1)) {
                    return true;
                }

                // Backtrack if filling failed
                board.setValue(row, col, 0);
            }
        }

        // No valid number found for this cell — trigger backtracking
        return false;
    }
}
