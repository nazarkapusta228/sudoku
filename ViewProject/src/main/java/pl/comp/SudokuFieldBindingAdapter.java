package pl.comp;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

import java.util.function.UnaryOperator;

public class SudokuFieldBindingAdapter {

    /**
     * Двостороннє зв'язування TextField і SudokuField.
     * Дозволяє вводити тільки числа 1-9, пусте поле = 0.
     */
    public static void bind(TextField textField, SudokuField field) {
        if (!textField.isEditable()) return;

        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();
            if (newText.isEmpty() || newText.matches("[1-9]")) return change;
            return null;
        };
        TextFormatter<String> textFormatter = new TextFormatter<>(filter);
        textField.setTextFormatter(textFormatter);

        textField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.isEmpty()) {
                field.setFieldValue(0);
            } else {
                field.setFieldValue(Integer.parseInt(newVal));
            }
        });
    }
}
