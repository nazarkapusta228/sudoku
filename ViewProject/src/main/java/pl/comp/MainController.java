package pl.comp;

import javafx.collections.FXCollections;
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

import java.io.File;
import java.util.Locale;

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
    private Button startButton;

    @FXML
    private Button exitButton;

    @FXML
    private Button showAuthors;

    @FXML
    private Label authorsLabel;

    private Stage stage;
    private final FileSudokuBoardDao fileDao = new FileSudokuBoardDao("sudoku_boards");

    @FXML
    protected void initialize() {
        // ComboBox для мов
        languageComboBox.setItems(FXCollections.observableArrayList("English", "Polski"));
        languageComboBox.setValue("English"); // дефолтна мова
        LocaleManager.setLocale(Locale.ENGLISH); // встановлюємо дефолтну мову

        languageComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("English".equals(newVal)) {
                LocaleManager.setLocale(Locale.ENGLISH);
            } else {
                LocaleManager.setLocale(new Locale("pl"));
            }
            updateTexts();
        });

        // ComboBox для складності
        difficultyComboBox.setItems(FXCollections.observableArrayList(DifficultyLevel.values()));
        difficultyComboBox.setValue(DifficultyLevel.EASY);

        difficultyComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(DifficultyLevel object) {
                if (object == null) {
                    return "";
                }
                return switch (object) {
                    case EASY -> LocaleManager.getMessage("difficulty.easy");
                    case MEDIUM -> LocaleManager.getMessage("difficulty.medium");
                    case HARD -> LocaleManager.getMessage("difficulty.hard");
                };
            }

            @Override
            public DifficultyLevel fromString(String string) {
                return null;
            }
        });

        updateTexts(); // початкове оновлення UI
    }

    public void setStage(Stage stage) {
        this.stage = stage;
        updateTexts();
    }

    public void updateTexts() {
        titleLabel.setText(LocaleManager.getMessage("main.title"));
        difficultyLabel.setText(LocaleManager.getMessage("main.chooseDifficulty"));
        startButton.setText(LocaleManager.getMessage("main.start"));
        exitButton.setText(LocaleManager.getMessage("main.exit"));
        showAuthors.setText(LocaleManager.getMessage("main.authors"));

        DifficultyLevel selected = difficultyComboBox.getValue();
        difficultyComboBox.setItems(FXCollections.observableArrayList(DifficultyLevel.values()));
        difficultyComboBox.setValue(selected);

        if (stage != null) {
            stage.setTitle(LocaleManager.getMessage("main.title"));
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
                cell.setStyle(((row / 3 + col / 3) % 2 == 0 ? "-fx-background-color: #f0f0f0;" :
                        "-fx-background-color: white;")
                        + "-fx-border-color: black;"
                        + "-fx-border-width: " + ((row % 3 == 0) ? "1.5" : "0.5") + " "
                        + ((col == 8) ? "1.5" : "0.5") + " "
                        + ((row == 8) ? "1.5" : "0.5") + " "
                        + ((col % 3 == 0) ? "1.5" : "0.5") + ";");

                SudokuField field = board.getRow(row).getFields().get(col);

                if (field.getFieldValue() != 0) {
                    cell.setText(String.valueOf(field.getFieldValue()));
                    cell.setEditable(false);
                    fixed[row][col] = true;
                }

                SudokuFieldBindingAdapter.bind(cell, field, board, row, col);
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
                        String style = ((r / 3 + c / 3) % 2 == 0 ? "-fx-background-color: #f0f0f0;" : ""
                                + "-fx-background-color: white;")
                                + "-fx-border-color: black;"
                                + "-fx-border-width: " + ((r % 3 == 0) ? "1.5" : "0.5") + " "
                                + ((c == 8) ? "1.5" : "0.5") + " "
                                + ((r == 8) ? "1.5" : "0.5") + " "
                                + ((c % 3 == 0) ? "1.5" : "0.5") + ";";
                        cells[r][c].setStyle(style);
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

        stage.setScene(new Scene(layout, 350, 550));
        stage.setTitle(LocaleManager.getMessage("game.title"));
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
                new Alert(Alert.AlertType.ERROR, "Failed to save board: " + ex.getMessage()).show();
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
                new Alert(Alert.AlertType.ERROR, "Failed to load board: " + ex.getMessage()).show();
            }
        }
    }

    @FXML
    private void showAuthors() {
        authorsLabel.setText(LocaleManager.getAuthors());
    }

    private void showMainMenu(Stage stage) {
        stage.setScene(difficultyComboBox.getScene());
        stage.setTitle(LocaleManager.getMessage("main.title"));
    }

    @FXML
    protected void exitGame() {
        Stage stage = (Stage) difficultyComboBox.getScene().getWindow();
        stage.close();
    }
}
