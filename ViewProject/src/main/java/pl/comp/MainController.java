package pl.comp;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.converter.IntegerStringConverter;
import pl.comp.exceptions.ExceptionMessageProvider;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;

public class MainController {

    @FXML
    private ComboBox<DifficultyLevel> difficultyComboBox;

    @FXML
    private ComboBox<String> languageComboBox;

    @FXML
    private Label titleLabel;

    @FXML
    private Label difficultyLabel;

    @FXML
    private Button showAuthors;

    @FXML
    private Label authorsLabel;

    private final FileSudokuBoardDao fileDao = new FileSudokuBoardDao("sudoku_boards");

    @FXML
    protected void initialize() {

        languageComboBox.getItems().addAll("English", "Polski");
        languageComboBox.setValue(LocaleManager.getLocale().getLanguage().equals("pl") ? "Polski" : "English");

        languageComboBox.setOnAction(e -> {
            String selected = languageComboBox.getValue();
            Locale newLocale = "Polski".equals(selected) ? new Locale("pl") : Locale.ENGLISH;

            LocaleManager.setLocale(newLocale);
            ExceptionMessageProvider.setLocale(newLocale);

            reloadScene();
        });

        difficultyComboBox.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(DifficultyLevel item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(LocaleManager.getMessage("difficulty." + item.name().toLowerCase()));
                }
            }
        });

        difficultyComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(DifficultyLevel item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(LocaleManager.getMessage("difficulty." + item.name().toLowerCase()));
                }
            }
        });

        difficultyComboBox.getItems().addAll(DifficultyLevel.values());
        difficultyComboBox.setValue(DifficultyLevel.EASY);

        updateTexts();
    }

    private void updateTexts() {
        titleLabel.setText(LocaleManager.getMessage("main.title"));
        difficultyLabel.setText(LocaleManager.getMessage("main.chooseDifficulty"));

        difficultyComboBox.getItems().setAll(DifficultyLevel.values());
        difficultyComboBox.setValue(DifficultyLevel.EASY);

        showAuthors.setText(LocaleManager.getMessage("main.authors"));
    }

    private void reloadScene() {
        try {
            Stage stage = (Stage) titleLabel.getScene().getWindow();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pl/comp/main-menu.fxml"));
            loader.setResources(LocaleManager.getBundle());

            Parent root = loader.load();

            stage.setScene(new Scene(root, 300, 350));

            MainController controller = loader.getController();
            controller.updateTexts();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    protected void startGame() {
        DifficultyLevel difficulty = difficultyComboBox.getValue();
        if (difficulty == null) {
            difficulty = DifficultyLevel.EASY;
        }

        SudokuSolver solver = new BacktrackingSudokuSolver();
        SudokuBoard board = new SudokuBoard(solver);
        board.solveGame();
        difficulty.removeFields(board);
        Stage stage = (Stage) difficultyComboBox.getScene().getWindow();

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
                    cell.setEditable(false);
                    fixed[row][col] = true;
                    cell.setStyle(baseCellStyle(row, col) + " -fx-background-color: #ffffff;");
                } else {
                    UnaryOperator<TextFormatter.Change> filter = change -> {
                        String newText = change.getControlNewText();
                        return (newText.isEmpty() || newText.matches("[1-9]")) ? change : null;
                    };
                    cell.setTextFormatter(new TextFormatter<>(new IntegerStringConverter(), null, filter));
                    cell.setStyle(baseCellStyle(row, col) + " -fx-background-color: #ffffff;");
                }

                final int r = row;
                final int c = col;
                cell.textProperty().addListener((obs, oldVal, newVal) -> {
                    int val = 0;
                    if (!newVal.isEmpty()) {
                        val = Integer.parseInt(newVal);
                    }
                    board.set(r, c, val);
                    validateBoard(board, cells, fixed);
                });

                cells[row][col] = cell;
                grid.add(cell, col, row);
            }
        }

        Button clearButton = new Button(LocaleManager.getMessage("game.clear"));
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
        });

        Button saveButton = new Button(LocaleManager.getMessage("game.save"));
        saveButton.setOnAction(e -> saveBoard(stage, board));

        Button loadButton = new Button(LocaleManager.getMessage("game.load"));
        loadButton.setOnAction(e -> loadBoard(stage));

        Button backButton = new Button(LocaleManager.getMessage("game.back"));
        backButton.setOnAction(e -> showMainMenu(stage));

        VBox layout = new VBox(10, grid, clearButton, saveButton, loadButton, backButton);
        layout.setPadding(new Insets(10));
        layout.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(layout, 370, 550));
        stage.setTitle(LocaleManager.getMessage("game.title"));

        validateBoard(board, cells, fixed);
    }

    private void validateBoard(SudokuBoard board, TextField[][] cells, boolean[][] fixed) {
        boolean complete = true;

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                String style = baseCellStyle(r, c);
                int val = board.get(r, c);

                if (fixed[r][c]) {
                    cells[r][c].setStyle(style + " -fx-background-color: #ffffff;");
                    continue;
                }

                if (val == 0) {
                    cells[r][c].setStyle(style + " -fx-background-color: #ffffff;");
                    complete = false;
                } else {
                    boolean valid = isCellValid(board, r, c, val);
                    cells[r][c].setStyle(
                            style + (valid ? " -fx-background-color: #ccffcc;" : " -fx-background-color: #ffcccc;")
                    );
                }
            }
        }

        if (complete) {
            Alert alert = board.isBoardValid()
                    ? new Alert(Alert.AlertType.INFORMATION, LocaleManager.getMessage("alert.win"))
                    : new Alert(Alert.AlertType.WARNING, LocaleManager.getMessage("alert.error"));
            alert.show();
        }
    }

    private boolean isCellValid(SudokuBoard board, int r, int c, int val) {
        for (int i = 0; i < 9; i++) {
            if (i != c && board.get(r, i) == val) {
                return false;
            }
            if (i != r && board.get(i, c) == val) {
                return false;
            }
        }

        int startRow = (r / 3) * 3;
        int startCol = (c / 3) * 3;
        for (int i = startRow; i < startRow + 3; i++) {
            for (int j = startCol; j < startCol + 3; j++) {
                if ((i != r || j != c) && board.get(i, j) == val) {
                    return false;
                }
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
        fileChooser.setTitle(LocaleManager.getMessage("game.save"));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Sudoku files", "*.sudoku"));

        File initialDir = new File(fileDao.getDirectoryPath());
        if (initialDir.exists()) {
            fileChooser.setInitialDirectory(initialDir);
        }

        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try {
                fileDao.write(file.getAbsolutePath(), board);
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR,
                        LocaleManager.getMessage("game.save") + " failed: " + ex.getMessage()).show();
            }
        }
    }

    private void loadBoard(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(LocaleManager.getMessage("game.load"));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Sudoku files", "*.sudoku"));

        File initialDir = new File(fileDao.getDirectoryPath());
        if (initialDir.exists()) {
            fileChooser.setInitialDirectory(initialDir);
        }

        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            try {
                SudokuBoard board = fileDao.read(file.getAbsolutePath());
                showGameBoard(board, stage);
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR,
                        LocaleManager.getMessage("game.load") + " failed: " + ex.getMessage()).show();
            }
        }
    }

    private void showMainMenu(Stage stage) {
        Scene scene = difficultyComboBox.getScene();
        stage.setScene(scene);
        stage.setTitle(LocaleManager.getMessage("main.title"));
    }

    @FXML
    protected void showAuthors() {
        List<String> authors = AppResources.getAuthors();
        String authorsText = String.join(", ", authors);
        authorsLabel.setText(authorsText);
    }

    @FXML
    protected void exitGame() {
        ((Stage) difficultyComboBox.getScene().getWindow()).close();
    }
}
