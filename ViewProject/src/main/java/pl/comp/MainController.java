package pl.comp;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import javafx.util.converter.IntegerStringConverter;

import java.util.function.UnaryOperator;

public class MainController {

    @FXML
    private ComboBox<DifficultyLevel> difficultyComboBox;

    @FXML
    protected void initialize() {
        difficultyComboBox.getItems().addAll(DifficultyLevel.values());
        difficultyComboBox.setValue(DifficultyLevel.EASY);
    }

    @FXML
    protected void startGame() {
        DifficultyLevel difficulty = difficultyComboBox.getValue();
        if (difficulty == null) difficulty = DifficultyLevel.EASY;

        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();
        difficulty.removeFields(board);

        showGameBoard(board);
    }

    private void showGameBoard(SudokuBoard board) {
        Stage stage = (Stage) difficultyComboBox.getScene().getWindow();

        GridPane grid = new GridPane();
        grid.setHgap(1);
        grid.setVgap(1);
        grid.setPadding(new Insets(10));
        grid.setStyle("-fx-border-color: black; -fx-border-width: 2px;");

        TextField[][] cells = new TextField[9][9];
        boolean[][] fixed = new boolean[9][9];

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                TextField cell = new TextField();
                cell.setPrefSize(35, 35);
                cell.setAlignment(Pos.CENTER);

                SudokuField field = board.getRow(row).getFields().get(col);
                SudokuFieldBindingAdapter.bind(cell, field);

                if (field.getFieldValue() != 0) {
                    cell.setText(String.valueOf(field.getFieldValue()));
                    cell.setEditable(false);
                    fixed[row][col] = true;
                } else {
                    // TextFormatter для обмеження вводу тільки 1-9
                    UnaryOperator<TextFormatter.Change> filter = change -> {
                        String newText = change.getControlNewText();
                        if (newText.isEmpty() || newText.matches("[1-9]")) {
                            return change;
                        }
                        return null;
                    };
                    StringConverter<Integer> converter = new IntegerStringConverter();
                    cell.setTextFormatter(new TextFormatter<>(converter, null, filter));
                }

                final int r = row;
                final int c = col;

                // Listener для оновлення дошки та підсвічування
                cell.textProperty().addListener((obs, oldVal, newVal) -> {
                    int val = 0;
                    if (!newVal.isEmpty()) val = Integer.parseInt(newVal);
                    board.set(r, c, val);
                    validateBoard(board, cells, fixed);
                });

                cells[row][col] = cell;
                grid.add(cell, col, row);
            }
        }

        Button clearButton = new Button("Clear Board");
        clearButton.setOnAction(e -> {
            for (int r = 0; r < 9; r++) {
                for (int c = 0; c < 9; c++) {
                    if (!fixed[r][c]) {
                        cells[r][c].setText("");
                        board.set(r, c, 0);
                    }
                }
            }
            validateBoard(board, cells, fixed);
        });

        Button backButton = new Button("Back to the menu");
        backButton.setOnAction(e -> showMainMenu(stage));

        VBox layout = new VBox(10, grid, clearButton, backButton);
        layout.setPadding(new Insets(10));
        layout.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(layout, 400, 500));
        stage.setTitle("Sudoku - Game");

        validateBoard(board, cells, fixed);
    }

    private void validateBoard(SudokuBoard board, TextField[][] cells, boolean[][] fixed) {
        boolean complete = true;

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                String style = baseCellStyle(r, c);

                if (fixed[r][c]) {
                    // Початкові клітинки білий фон
                    cells[r][c].setStyle(style + " -fx-background-color: #ffffff;");
                    continue;
                }

                int val = board.get(r, c);
                if (val == 0) {
                    cells[r][c].setStyle(style + " -fx-background-color: #ffffff;");
                    complete = false;
                } else {
                    // перевірка валідності без врахування самої клітинки
                    boolean valid = true;
                    for (int i = 0; i < 9; i++) {
                        if (i != c && board.get(r, i) == val) valid = false;
                        if (i != r && board.get(i, c) == val) valid = false;
                    }
                    int startRow = (r / 3) * 3;
                    int startCol = (c / 3) * 3;
                    outer:
                    for (int i = startRow; i < startRow + 3; i++) {
                        for (int j = startCol; j < startCol + 3; j++) {
                            if ((i != r || j != c) && board.get(i, j) == val) {
                                valid = false;
                                break outer;
                            }
                        }
                    }

                    cells[r][c].setStyle(style + (valid ? " -fx-background-color: #ccffcc;" : " -fx-background-color: #ffcccc;"));
                }
            }
        }

        if (complete) {
            Alert alert;
            if (board.isBoardValid()) {
                alert = new Alert(Alert.AlertType.INFORMATION, "Congratulations! You solved the Sudoku correctly!");
            } else {
                alert = new Alert(Alert.AlertType.WARNING, "Board is full but contains errors.");
            }
            alert.show();
        }
    }

    private String baseCellStyle(int row, int col) {
        return "-fx-border-color: #000000; -fx-border-width: "
                + (row % 3 == 0 ? "2" : "1") + "px "
                + (col % 3 == 2 ? "2" : "1") + "px "
                + (row % 3 == 2 ? "2" : "1") + "px "
                + (col % 3 == 0 ? "2" : "1") + "px;";
    }

    private void showMainMenu(Stage stage) {
        Scene scene = difficultyComboBox.getScene();
        stage.setScene(scene);
        stage.setTitle("Sudoku - Main menu");
    }

    @FXML
    protected void exitGame() {
        Stage stage = (Stage) difficultyComboBox.getScene().getWindow();
        stage.close();
    }
}
