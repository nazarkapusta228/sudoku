package pl.lodz.p;

public class SudokuBoard {
    private final SudokuSolver solver;   // dependency injected via interface
    private final int[] board = new int[81];

    //zad 4
    private final SudokuField[] board1 = new SudokuField[81];
    private final SudokuColumn[] column = new SudokuColumn[9];
    private final SudokuRow[] row = new SudokuRow[9];
    private final SudokuBox[] box = new SudokuBox[9];



    public SudokuBoard(SudokuSolver solver) {
        this.solver = solver;
    }

    public void setValue(int row, int col, int value) {
        if (row < 0 || row > 8) {
            throw new IllegalArgumentException("Board only has 9 rows. Row must be between 0 and 8.");
        }
        if (col < 0 || col > 8) {
            throw new IllegalArgumentException("Board only has 9 columns. Column must be between 0 and 8.");
        }
        if (value < 0 || value > 9) {
            throw new IllegalArgumentException("Value must be between 0 and 9.");
        }

        board[row * 9 + col] = value;
    }

    public int getValue(int row, int col) {
        if (row < 0 || row > 8) {
            throw new IllegalArgumentException("Board only has 9 rows. Row must be between 0 and 8.");
        }
        if (col < 0 || col > 8) {
            throw new IllegalArgumentException("Board only has 9 columns. Column must be between 0 and 8.");
        }

        return board[row * 9 + col];
    }

    public boolean isValid(int row, int col, int num) {
        if (row < 0 || row > 8) {
            throw new IllegalArgumentException("Board only has 9 rows. Row must be between 0 and 8.");
        }
        if (col < 0 || col > 8) {
            throw new IllegalArgumentException("Board only has 9 columns. Column must be between 0 and 8.");
        }
        if (num < 0 || num > 9) {
            throw new IllegalArgumentException("Number must be between 0 and 9.");
        }

        // check if the number already exists in the same row or column
        for (int i = 0; i < 9; i++) {
            if (getValue(row, i) == num) {
                return false;
            }

            if (getValue(i, col) == num) {
                return false;
            }
        }

        // check if the number already exists in the same 3x3 subgrid
        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;

        for (int r = startRow; r < startRow + 3; r++) {
            for (int c = startCol; c < startCol + 3; c++) {
                if (getValue(r, c) == num) {
                    return false;
                }
            }
        }

        return true;
    }

    // check if the current board is valid according to Sudoku rules
    public boolean checkBoard() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                int value = getValue(row, col);
                setValue(row, col, 0);
                if (!isValid(row, col, value)) {
                    setValue(row, col, value);
                    return false;
                }
                setValue(row, col, value);
            }
        }
        return true;
    }

    //zad 4
    public SudokuRow getRow(int col){
        return null;
    }
    public SudokuColumn getColumn(int row){
        return null;
    }
    public SudokuBox getBox(int row, int col){
        return null;
    }





    // now solveGame() simply delegates solving to the injected solver
    public void solveGame() {
        solver.solve(this);
    }
}
