package pl.comp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pl.comp.exceptions.DataAccessException;
import pl.comp.exceptions.GameException;
import pl.comp.exceptions.ValidationException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileSudokuBoardDaoTest {

    @TempDir
    Path tempDir;

    private SudokuBoard board;

    @BeforeEach
    void setUp() {
        SudokuSolver solver = new BacktrackingSudokuSolver();
        board = new SudokuBoard(solver);
        board.solveGame();
        assertTrue(board.isBoardValid());
    }

    @Test
    void constructor_shouldCreateDirectoryIfNotExists() {
        Path newDir = tempDir.resolve("newDir");

        assertDoesNotThrow(() -> {
            try (FileSudokuBoardDao dao = new FileSudokuBoardDao(newDir.toString())) {
                assertTrue(Files.exists(newDir));
            }
        });
    }

    @Test
    void constructor_shouldWrapIOException() throws IOException {
        Path fileInsteadOfDir = tempDir.resolve("notDir");
        Files.createFile(fileInsteadOfDir);

        DataAccessException ex = assertThrows(
                DataAccessException.class,
                () -> new FileSudokuBoardDao(fileInsteadOfDir.toString())
        );

        assertNotNull(ex.getCause());
        assertInstanceOf(IOException.class, ex.getCause());
    }

    @Test
    void write_shouldPersistBoard() {
        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            assertDoesNotThrow(() -> dao.write("board", board));
            assertTrue(Files.exists(tempDir.resolve("board.sudoku")));
        }
    }

    @Test
    void write_nullName_shouldThrowValidationException() {
        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            assertThrows(ValidationException.class, () -> dao.write(null, board));
            assertThrows(ValidationException.class, () -> dao.write("", board));
            assertThrows(ValidationException.class, () -> dao.write("   ", board));
        }
    }

    @Test
    void write_nullBoard_shouldThrowValidationException() {
        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            assertThrows(ValidationException.class, () -> dao.write("x", null));
        }
    }

    @Test
    void write_shouldWrapIOException() throws IOException {
        Path dirAsFile = tempDir.resolve("board.sudoku");
        Files.createDirectories(dirAsFile);

        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            DataAccessException ex = assertThrows(
                    DataAccessException.class,
                    () -> dao.write("board", board)
            );

            assertNotNull(ex.getCause());
            assertInstanceOf(IOException.class, ex.getCause());
        }
    }

    @Test
    void read_shouldLoadBoard() {
        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            dao.write("board", board);
            SudokuBoard loaded = dao.read("board");

            assertEquals(board, loaded);
            assertTrue(loaded.isBoardValid());
        }
    }

    @Test
    void read_nonExistingFile_shouldThrowDataAccessException() {
        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            assertThrows(DataAccessException.class, () -> dao.read("missing"));
        }
    }

    @Test
    void read_corruptedFile_shouldWrapIOException() throws IOException {
        Path file = tempDir.resolve("bad.sudoku");
        Files.writeString(file, "trash");

        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            DataAccessException ex = assertThrows(
                    DataAccessException.class,
                    () -> dao.read("bad")
            );

            assertNotNull(ex.getCause());
            assertInstanceOf(IOException.class, ex.getCause());
        }
    }

    @Test
    void read_invalidName_shouldThrowValidationException() {
        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            assertThrows(ValidationException.class, () -> dao.read(null));
            assertThrows(ValidationException.class, () -> dao.read(""));
            assertThrows(ValidationException.class, () -> dao.read("   "));
        }
    }

    @Test
    void names_shouldReturnOnlySudokuFiles() throws IOException {
        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            dao.write("a", board);
            dao.write("b", board);

            Files.createFile(tempDir.resolve("x.txt"));
            Files.createDirectories(tempDir.resolve("dir.sudoku"));
            Files.createFile(tempDir.resolve(".hidden.sudoku"));

            List<String> names = dao.names();

            assertEquals(2, names.size());
            assertTrue(names.contains("a"));
            assertTrue(names.contains("b"));
        }
    }

    @Test
    void names_afterClose_shouldThrowGameException() {
        FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString());
        dao.close();

        assertThrows(GameException.class, dao::names);
    }

    @Test
    void operations_afterClose_shouldThrowGameException() {
        FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString());
        dao.close();

        assertThrows(GameException.class, () -> dao.read("x"));
        assertThrows(GameException.class, () -> dao.write("x", board));
    }

    @Test
    void close_shouldBeIdempotent() {
        FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString());
        assertDoesNotThrow(dao::close);
        assertDoesNotThrow(dao::close);
    }

    @Test
    void multipleDaoInstances_shouldWorkIndependently() {
        try (FileSudokuBoardDao dao1 = new FileSudokuBoardDao(tempDir.toString());
             FileSudokuBoardDao dao2 = new FileSudokuBoardDao(tempDir.toString())) {

            dao1.write("one", board);
            dao2.write("two", board);

            assertDoesNotThrow(() -> dao1.read("one"));
            assertDoesNotThrow(() -> dao2.read("two"));
        }
    }

    @Test
    void getDirectoryPath_shouldReturnOriginalPath() {
        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            assertEquals(tempDir.toString(), dao.getDirectoryPath());
        }
    }

    @Test
    void autoCloseable_behavior_shouldWorkCorrectly() {
        FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString());

        assertDoesNotThrow(dao::close);

        assertDoesNotThrow(dao::close);

        assertThrows(GameException.class, () -> dao.read("any"));
        assertThrows(GameException.class, () -> dao.write("any", new SudokuBoard(new BacktrackingSudokuSolver())));
        assertThrows(GameException.class, dao::names);
    }

}
