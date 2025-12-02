package pl.comp;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

import java.util.function.UnaryOperator;

public class SudokuFieldBindingAdapter {

    public static void bind(TextField textField, SudokuField field, SudokuBoard board, int row, int col) {

        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();
            if (newText.isEmpty() || newText.matches("[1-9]")) {
                return change;
            }
            return null;
        };

        TextFormatter<String> textFormatter = new TextFormatter<>(filter);
        textField.setTextFormatter(textFormatter);

        textField.textProperty().addListener((obs, oldVal, newVal) -> {
            int val = newVal.isEmpty() ? 0 : Integer.parseInt(newVal);

            field.setFieldValue(0);

            boolean valid = (val == 0) || board.isValid(row, col, val);

            field.setFieldValue(val);

            if (val == 0) {
                textField.setStyle("-fx-control-inner-background: white;");
            } else if (valid) {
                textField.setStyle("-fx-control-inner-background: #b6fcb6;"); // зелений
            } else {
                textField.setStyle("-fx-control-inner-background: #ff9999;"); // червоний
            }
        });

        field.valueProperty().addListener((obs, oldVal, newVal) -> {
            String txt = newVal.intValue() == 0 ? "" : String.valueOf(newVal);
            if (!textField.getText().equals(txt)) {
                textField.setText(txt);
            }
        });
    }
}
