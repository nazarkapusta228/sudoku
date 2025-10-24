package pl.lodz.p;

public class SudokuRow extends SudokuVerifier{
    private final SudokuField[] row = new SudokuField[9];

    public SudokuRow(SudokuField[] fields) {
        super(fields);
        if (fields.length != 9) {
            throw new IllegalArgumentException("Row must have 9 fields");
        }
        System.arraycopy(fields, 0, this.row, 0, 9);
    }

}
