package pl.lodz.p;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Arrays;
import java.util.List;


public class SudokuBoard {

    private final SudokuSolver solver;

    private final List<SudokuField> board;
    private final List<SudokuColumn> columns;
    private final List<SudokuRow> rows;
    private final List<SudokuBox> boxes;

    public SudokuBoard(SudokuSolver solver) {
        this.solver = solver;

        board = Arrays.asList(new SudokuField[81]);
        for (int i = 0; i < 81; i++) {
            board.set(i, new SudokuField());
        }

        rows = Arrays.asList(new SudokuRow[9]);
        for (int r = 0; r < 9; r++) {
            List<SudokuField> rowFields = Arrays.asList(new SudokuField[9]);
            for (int c = 0; c < 9; c++) {
                rowFields.set(c, board.get(r * 9 + c));
            }
            rows.set(r, new SudokuRow(rowFields));
        }

        columns = Arrays.asList(new SudokuColumn[9]);
        for (int c = 0; c < 9; c++) {
            List<SudokuField> colFields = Arrays.asList(new SudokuField[9]);
            for (int r = 0; r < 9; r++) {
                colFields.set(r, board.get(r * 9 + c));
            }
            columns.set(c, new SudokuColumn(colFields));
        }

        boxes = Arrays.asList(new SudokuBox[9]);
        for (int br = 0; br < 3; br++) {
            for (int bc = 0; bc < 3; bc++) {
                List<SudokuField> boxFields = Arrays.asList(new SudokuField[9]);
                int index = 0;
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        int x = br * 3 + r;
                        int y = bc * 3 + c;
                        boxFields.set(index++, board.get(x * 9 + y));
                    }
                }
                boxes.set(br * 3 + bc, new SudokuBox(boxFields));
            }
        }
    }

    public void set(int x, int y, int value) {
        if (x < 0 || x > 8 || y < 0 || y > 8 || value < 0 || value > 9) {
            throw new IllegalArgumentException("Invalid row, column, or value.");
        }
        board.get(x * 9 + y).setFieldValue(value);
    }

    public int get(int x, int y) {
        if (x < 0 || x > 8 || y < 0 || y > 8) {
            throw new IllegalArgumentException("Invalid row or column.");
        }
        return board.get(x * 9 + y).getFieldValue();
    }

    public boolean isValid(int row, int col, int num) {
        if (row < 0 || row > 8 || col < 0 || col > 8 || num < 0 || num > 9) {
            throw new IllegalArgumentException("Invalid row, column, or number.");
        }

        for (int i = 0; i < 9; i++) {
            if (get(row, i) == num || get(i, col) == num) {
                return false;
            }
        }

        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;

        for (int r = startRow; r < startRow + 3; r++) {
            for (int c = startCol; c < startCol + 3; c++) {
                if (get(r, c) == num) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean checkBoard() {
        for (int i = 0; i < 9; i++) {
            if (!rows.get(i).verify() || !columns.get(i).verify() || !boxes.get(i).verify()) {
                return false;
            }
        }
        return true;
    }

    public boolean isBoardValid() {
        return checkBoard();
    }

    public SudokuRow getRow(int y) {
        if (y < 0 || y > 8) {
            throw new IllegalArgumentException("Invalid column.");
        }
        return rows.get(y);
    }

    public SudokuColumn getColumn(int x) {
        if (x < 0 || x > 8) {
            throw new IllegalArgumentException("Invalid row.");
        }
        return columns.get(x);
    }

    public SudokuBox getBox(int x, int y) {
        if (x < 0 || x > 8 || y < 0 || y > 8) {
            throw new IllegalArgumentException("Invalid row or column.");
        }
        return boxes.get((x / 3) * 3 + (y / 3));
    }

    public void solveGame() {
        solver.solve(this);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SudokuBoard)) {
            return false;
        }
        SudokuBoard other = (SudokuBoard) obj;
        return new EqualsBuilder()
                .append(board, other.board)
                .append(rows, other.rows)
                .append(columns, other.columns)
                .append(boxes, other.boxes)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(board)
                .append(rows)
                .append(columns)
                .append(boxes)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
                .append("board", board)
                .append("rows", rows)
                .append("columns", columns)
                .append("boxes", boxes)
                .toString();
    }
}

