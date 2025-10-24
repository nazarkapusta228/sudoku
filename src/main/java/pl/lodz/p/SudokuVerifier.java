package pl.lodz.p;

import java.util.ArrayList;
import java.util.List;

public abstract class SudokuVerifier {
    protected final SudokuField[] fields = new SudokuField[9];

    SudokuVerifier(SudokuField[] fields) {
        System.arraycopy(fields, 0, this.fields, 0, 9);
    }

    public boolean verify() {
        List<Integer> numbers = new ArrayList<>();
        for (SudokuField field : fields) {
            int value = field.getFieldValue();

            if (value == 0) {
                continue;
            }

            if (numbers.contains(value)) {
                return false;
            }
            numbers.add(value);
        }
        return true;
    }
}
