package pl.lodz.p;

import java.util.ArrayList;
import java.util.List;

public abstract class SudokuVerifier {
    protected final List<SudokuField> fields;

    SudokuVerifier(List<SudokuField> fields) {
        this.fields = fields;
    }

    public boolean verify() {
        List<Integer> numbers = new ArrayList<>();

        for (SudokuField field : fields) {
            int value = field.getFieldValue();

            if (numbers.contains(value)) {
                return false;
            }

            numbers.add(value);
        }
        return true;
    }
}
