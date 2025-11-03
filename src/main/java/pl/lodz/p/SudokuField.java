package pl.lodz.p;

public class SudokuField {
    private int value;

    public int getFieldValue() {
        return value;
    }

    //sprawdzac w testach
    public void setFieldValue(int value) {
        if (value < 0 || value > 9) {
            throw new IllegalArgumentException("Value must be between 0 and 9.");
        }
        this.value = value;
    }

    public SudokuField() {
        this.value = 0;
    }

}
