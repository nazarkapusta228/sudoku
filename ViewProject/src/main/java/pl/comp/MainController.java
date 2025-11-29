package pl.comp;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import javafx.util.converter.IntegerStringConverter;

import java.io.File;
import java.util.function.UnaryOperator;

public class MainController {

    @FXML
    private ComboBox<DifficultyLevel> difficultyComboBox;

    private final FileSudokuBoardDao fileDao = new FileSudokuBoardDao("sudoku_boards");

    @FXML
    protected void initialize() {
        difficultyComboBox.getItems().addAll(DifficultyLevel.values());
        difficultyComboBox.setValue(DifficultyLevel.EASY);
    }

    @FXML
    protected void startGame() {
        Stage stage = (Stage) difficultyComboBox.getScene().getWindow();
        DifficultyLevel difficulty = difficultyComboBox.getValue();
        if (difficulty == null) difficulty = DifficultyLevel.EASY;

        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();
        difficulty.removeFields(board);

        showGameBoard(board, stage);
    }

    private void showGameBoard(SudokuBoard board, Stage stage) {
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
                    cell.setStyle(baseCellStyle(row, col) + " -fx-background-color: #ffffff;");
                } else {
                    UnaryOperator<TextFormatter.Change> filter = change -> {
                        String newText = change.getControlNewText();
                        if (newText.isEmpty() || newText.matches("[1-9]")) return change;
                        return null;
                    };
                    StringConverter<Integer> converter = new IntegerStringConverter();
                    cell.setTextFormatter(new TextFormatter<>(converter, null, filter));
                    cell.setStyle(baseCellStyle(row, col) + " -fx-background-color: #ffffff;");
                }

                final int r = row;
                final int c = col;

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
                        cells[r][c].setStyle(baseCellStyle(r, c) + " -fx-background-color: #ffffff;");
                    }
                }
            }
            validateBoard(board, cells, fixed);
        });

        Button backButton = new Button("Back to the menu");
        backButton.setOnAction(e -> showMainMenu(stage));

        Button saveButton = new Button("Save Board");
        saveButton.setOnAction(e -> saveBoard(stage, board));

        Button loadButton = new Button("Load Board");
        loadButton.setOnAction(e -> loadBoard(stage));

        VBox layout = new VBox(10, grid, clearButton, saveButton, loadButton, backButton);
        layout.setPadding(new Insets(10));
        layout.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(layout, 400, 550));
        stage.setTitle("Sudoku - Game");

        validateBoard(board, cells, fixed);
    }

    private void validateBoard(SudokuBoard board, TextField[][] cells, boolean[][] fixed) {
        boolean complete = true;

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                String style = baseCellStyle(r, c);

                if (fixed[r][c]) {
                    cells[r][c].setStyle(style + " -fx-background-color: #ffffff;");
                    continue;
                }

                int val = board.get(r, c);
                if (val == 0) {
                    cells[r][c].setStyle(style + " -fx-background-color: #ffffff;");
                    complete = false;
                } else {
                    boolean valid = isCellValid(board, r, c, val);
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

    private boolean isCellValid(SudokuBoard board, int r, int c, int val) {
        for (int i = 0; i < 9; i++) {
            if (i != c && board.get(r, i) == val) return false;
            if (i != r && board.get(i, c) == val) return false;
        }
        int startRow = (r / 3) * 3;
        int startCol = (c / 3) * 3;
        for (int i = startRow; i < startRow + 3; i++) {
            for (int j = startCol; j < startCol + 3; j++) {
                if ((i != r || j != c) && board.get(i, j) == val) return false;
            }
        }
        return true;
    }

    private String baseCellStyle(int row, int col) {
        return "-fx-border-color: #000000; -fx-border-width: "
                + (row % 3 == 0 ? "2" : "1") + "px "
                + (col % 3 == 2 ? "2" : "1") + "px "
                + (row % 3 == 2 ? "2" : "1") + "px "
                + (col % 3 == 0 ? "2" : "1") + "px;";
    }

    private void saveBoard(Stage stage, SudokuBoard board) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Sudoku Board");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Sudoku files", "*.sudoku"));
        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try {
                fileDao.write(file.getAbsolutePath(), board);
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to save board: " + ex.getMessage());
                alert.show();
            }
        }
    }

    private void loadBoard(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Load Sudoku Board");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Sudoku files", "*.sudoku"));
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            try {
                SudokuBoard board = fileDao.read(file.getAbsolutePath());
                showGameBoard(board, stage);
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to load board: " + ex.getMessage());
                alert.show();
            }
        }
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
