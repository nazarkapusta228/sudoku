package pl.comp;

import javafx.beans.binding.Bindings;
import javafx.beans.property.adapter.JavaBeanIntegerProperty;
import javafx.beans.property.adapter.JavaBeanIntegerPropertyBuilder;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.util.StringConverter;

import java.util.function.UnaryOperator;

public class SudokuFieldBindingAdapter {

    /**
     * Dwustronne wiązanie TextField <-> SudokuField (JavaBean).
     * Dozwolone wartości: 1-9, puste pole = 0.
     *
     * @param textField The JavaFX TextField to bind to the SudokuField.
     * @param field The SudokuField instance to bind to the TextField.
     * @throws RuntimeException If the binding cannot be created due to a reflection error.
     */
    public static void bind(TextField textField, SudokuField field) {
        try {
            // JavaBean binding do modelu
            JavaBeanIntegerProperty fieldProperty =
                    JavaBeanIntegerPropertyBuilder.create()
                            .bean(field)
                            .name("fieldValue")
                            .build();

            // Własny konwerter: 0 <-> ""
            StringConverter<Integer> converter = new StringConverter<>() {
                @Override
                public String toString(Integer value) {
                    return (value == null || value == 0) ? "" : value.toString();
                }

                @Override
                public Integer fromString(String string) {
                    if (string == null || string.isBlank()) {
                        return 0;
                    }
                    return Integer.valueOf(string);
                }
            };

            // Walidacja: tylko 1-9 lub pusto
            UnaryOperator<TextFormatter.Change> filter = change -> {
                String newText = change.getControlNewText();
                return newText.matches("[1-9]?") ? change : null;
            };

            // TextFormatter spina walidację + konwersję
            TextFormatter<Integer> formatter =
                    new TextFormatter<>(converter, field.getFieldValue(), filter);

            textField.setTextFormatter(formatter);

            Bindings.bindBidirectional(
                    formatter.valueProperty(),
                    fieldProperty.asObject()
            );

        } catch (NoSuchMethodException e) {
            throw new RuntimeException("Failed to bind SudokuField", e);
        }
    }
}
