package pl.lodz.p;

public class SudokuBoard {
    private final SudokuSolver solver;   // dependency injected via interface
    private final int[] board = new int[81];

    public SudokuBoard(SudokuSolver solver) {
        this.solver = solver;
    }

    public void setValue(int row, int col, int value) {
        board[row * 9 + col] = value;
    }

    public int getValue(int row, int col) {
        return board[row * 9 + col];
    }

    public boolean isValid(int row, int col, int num) {
        // check if the number already exists in the same row or column
        for (int i = 0; i < 9; i++) {
            if (board[row * 9 + i] == num) {
                return false;
            }

            if (board[i * 9 + col] == num) {
                return false;
            }
        }

        // check if the number already exists in the same 3x3 subgrid
        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;

        for (int r = startRow; r < startRow + 3; r++) {
            for (int c = startCol; c < startCol + 3; c++) {
                if (board[r * 9 + c] == num) {
                    return false;
                }
            }
        }

        return true;
    }

    // now solveGame() simply delegates solving to the injected solver
    public void solveGame() {
        solver.solve(this);
    }


}
