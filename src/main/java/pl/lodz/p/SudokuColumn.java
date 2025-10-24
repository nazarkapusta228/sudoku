package pl.lodz.p;

public class SudokuColumn extends SudokuVerifier{
    private final  SudokuField[] column = new SudokuField[9];

    public SudokuColumn(SudokuField[] fields) {
        super(fields);
        if (fields.length != 9) {
            throw new IllegalArgumentException("Column must have 9 fields");
        }
        System.arraycopy(fields, 0, this.column, 0, 9);
    }

}