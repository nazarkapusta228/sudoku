package pl.lodz.p;

public class SudokuBox extends SudokuVerifier {
    private final SudokuField[] box = new SudokuField[9];

    public SudokuBox(SudokuField[] fields) {
        super(fields);

        System.arraycopy(fields, 0, this.box, 0, 9);
    }

}
