package pl.lodz.p;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainController {

    @FXML
    private ComboBox<DifficultyLevel> difficultyComboBox;

    @FXML
    private void initialize() {
        difficultyComboBox.getItems().addAll(DifficultyLevel.values());
        difficultyComboBox.setValue(DifficultyLevel.EASY);
    }

    @FXML
    private void startGame() {
        DifficultyLevel difficulty = difficultyComboBox.getValue();

        if (difficulty == null) {
            difficulty = DifficultyLevel.EASY;
        }

        // Створюємо та заповнюємо дошку
        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);

        // Викликаємо solveGame() замість solver.solve(board)
        board.solveGame();

        // Видаляємо поля згідно з рівнем складності
        difficulty.removeFields(board);

        // Показуємо гру
        showGameBoard(board);
    }

    private void showGameBoard(SudokuBoard board) {
        final Stage stage = (Stage) difficultyComboBox.getScene().getWindow();

        // Створюємо сітку для Sudoku
        GridPane grid = new GridPane();
        grid.setHgap(1);
        grid.setVgap(1);
        grid.setPadding(new Insets(10));
        grid.setStyle("-fx-border-color: black; -fx-border-width: 2px;");

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                TextField cell = new TextField();
                cell.setPrefSize(35, 35);
                cell.setAlignment(Pos.CENTER);

                // Додаємо товсті рамки для 3x3 блоків
                String style = "-fx-border-color: #000000; -fx-border-width: ";
                style += (row % 3 == 0 ? "2" : "1") + "px ";
                style += (col % 3 == 2 ? "2" : "1") + "px ";
                style += (row % 3 == 2 ? "2" : "1") + "px ";
                style += (col % 3 == 0 ? "2" : "1") + "px;";
                cell.setStyle(style);

                int value = board.get(row, col);
                if (value != 0) {
                    cell.setText(String.valueOf(value));
                    cell.setEditable(false);
                    cell.setStyle(cell.getStyle() + " -fx-font-weight: bold; "
                            + "-fx-background-color: #f0f0f0;");
                } else {
                    cell.setText("");
                    cell.setEditable(true);
                }

                // Валідація вводу
                final int finalRow = row;
                final int finalCol = col;
                cell.textProperty().addListener((obs, oldVal, newVal) -> {
                    if (!newVal.matches("[1-9]?")) {
                        cell.setText(oldVal);
                    } else if (!newVal.isEmpty()) {
                        try {
                            int num = Integer.parseInt(newVal);
                            board.set(finalRow, finalCol, num);
                        } catch (NumberFormatException e) {
                            cell.setText("");
                        }
                    } else {
                        board.set(finalRow, finalCol, 0);
                    }
                });

                grid.add(cell, col, row);
            }
        }

        // Кнопка назад
        Button backButton = new Button("Powrót do menu");
        backButton.setOnAction(e -> showMainMenu(stage));

        VBox layout = new VBox(10, grid, backButton);
        layout.setPadding(new Insets(10));
        layout.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(layout, 400, 450));
        stage.setTitle("Sudoku - Gra");
    }

    private void showMainMenu(Stage stage) {
        try {
            Scene scene = difficultyComboBox.getScene();
            stage.setScene(scene);
            stage.setTitle("Sudoku - Menu Główne");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void exitGame() {
        Stage stage = (Stage) difficultyComboBox.getScene().getWindow();
        stage.close();
    }
}