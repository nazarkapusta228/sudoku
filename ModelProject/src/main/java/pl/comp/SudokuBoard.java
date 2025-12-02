package pl.comp;

import org.apache.commons.lang3.builder.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.exceptions.SudokuBoardException;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class SudokuBoard implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final SudokuSolver solver;
    private List<SudokuField> board;
    private transient List<SudokuColumn> columns;
    private transient List<SudokuRow> rows;
    private transient List<SudokuBox> boxes;

    private static final Logger logger = LoggerFactory.getLogger(SudokuBoard.class);

    public SudokuBoard(SudokuSolver solver) {
        this.solver = solver;

        board = new ArrayList<>(81);
        for (int i = 0; i < 81; i++) {
            board.add(new SudokuField());
        }

        initRowsColumnsBoxes();
    }

    private void initRowsColumnsBoxes() {
        rows = new ArrayList<>();
        columns = new ArrayList<>();
        boxes = new ArrayList<>();

        for (int r = 0; r < 9; r++) {
            List<SudokuField> rowFields = new ArrayList<>();
            for (int c = 0; c < 9; c++) {
                rowFields.add(board.get(r * 9 + c));
            }
            rows.add(new SudokuRow(rowFields));
        }

        for (int c = 0; c < 9; c++) {
            List<SudokuField> colFields = new ArrayList<>();
            for (int r = 0; r < 9; r++) {
                colFields.add(board.get(r * 9 + c));
            }
            columns.add(new SudokuColumn(colFields));
        }

        for (int br = 0; br < 3; br++) {
            for (int bc = 0; bc < 3; bc++) {
                List<SudokuField> boxFields = new ArrayList<>();
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        boxFields.add(board.get((br * 3 + r) * 9 + bc * 3 + c));
                    }
                }
                boxes.add(new SudokuBox(boxFields));
            }
        }
    }

    public void set(int x, int y, int value) {
        try {
            if (x < 0 || x > 8 || y < 0 || y > 8 || value < 0 || value > 9) {
                throw new SudokuBoardException(LocaleManager.getErrorMessage("error.board.invalid"));
            }
            board.get(x * 9 + y).setFieldValue(value);
        } catch (SudokuBoardException e) {
            logger.error("Error setting value at ({}, {}) to {}", x, y, value, e);
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error setting value at ({}, {}) to {}", x, y, value, e);
            throw new SudokuBoardException(LocaleManager.getErrorMessage("error.board.invalid"), e);
        }
    }

    public int get(int x, int y) {
        if (x < 0 || x > 8 || y < 0 || y > 8) {
            throw new SudokuBoardException(LocaleManager.getErrorMessage("error.board.invalid"));
        }
        return board.get(x * 9 + y).getFieldValue();
    }

    public SudokuField getField(int index) {
        return board.get(index);
    }

    public boolean isValid(int row, int col, int num) {
        if (row < 0 || row > 8 || col < 0 || col > 8 || num < 0 || num > 9) {
            throw new SudokuBoardException(LocaleManager.getErrorMessage("error.board.invalid"));
        }

        for (int i = 0; i < 9; i++) {
            if (get(row, i) == num || get(i, col) == num) {
                return false;
            }
        }

        int startRow = row / 3 * 3;
        int startCol = col / 3 * 3;
        for (int r = startRow; r < startRow + 3; r++) {
            for (int c = startCol; c < startCol + 3; c++) {
                if (get(r, c) == num) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public SudokuBoard clone() {
        try {
            SudokuBoard cloned = (SudokuBoard) super.clone();
            cloned.board = new ArrayList<>(81);
            for (SudokuField field : this.board) {
                cloned.board.add(field.clone());
            }
            cloned.initRowsColumnsBoxes();
            return cloned;
        } catch (CloneNotSupportedException e) {
            logger.error("Cloning SudokuBoard failed", e);
            throw new SudokuBoardException(LocaleManager.getErrorMessage("error.board.invalid"), e);
        }
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        initRowsColumnsBoxes();
    }

    public boolean isBoardValid() {
        for (int i = 0; i < 9; i++) {
            if (!rows.get(i).verify() || !columns.get(i).verify() || !boxes.get(i).verify()) {
                return false;
            }
        }
        return true;
    }

    public SudokuRow getRow(int y) {
        if (y < 0 || y > 8) {
            throw new SudokuBoardException(LocaleManager.getErrorMessage("error.board.invalid"));
        }
        return rows.get(y);
    }

    public SudokuColumn getColumn(int x) {
        if (x < 0 || x > 8) {
            throw new SudokuBoardException(LocaleManager.getErrorMessage("error.board.invalid"));
        }
        return columns.get(x);
    }

    public SudokuBox getBox(int x, int y) {
        if (x < 0 || x > 8 || y < 0 || y > 8) {
            throw new SudokuBoardException(LocaleManager.getErrorMessage("error.board.invalid"));
        }
        return boxes.get(x / 3 * 3 + (y / 3));
    }

    public void solveGame() {
        try {
            solver.solve(this);
        } catch (Exception e) {
            logger.error("Error solving game", e);
            throw new SudokuBoardException(LocaleManager.getErrorMessage("error.solver.failure"), e);
        }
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
        return new EqualsBuilder().append(board, other.board).isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37).append(board).toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
                .append("board", board)
                .toString();
    }
}
