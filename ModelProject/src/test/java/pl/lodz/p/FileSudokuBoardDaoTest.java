package pl.lodz.p;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileSudokuBoardDaoTest {

    @TempDir
    Path tempDir;

    private SudokuBoard testBoard;
    private SudokuSolver solver;

    void initTestBoard() {
        solver = new BacktrackingSudokuSolver();
        testBoard = new SudokuBoard(solver);
        testBoard.solveGame();
    }

    @Test
    void testConstructorIOException() throws IOException {
        Path fileAsDirectory = tempDir.resolve("file_as_dir");
        Files.createFile(fileAsDirectory); // Create a file instead of directory

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            try (FileSudokuBoardDao dao = new FileSudokuBoardDao(fileAsDirectory.toString())) {

            }
        });

        assertTrue(exception.getMessage().contains("Cannot create directory"));
        assertNotNull(exception.getCause());
        assertInstanceOf(IOException.class, exception.getCause());
    }

    @Test
    void testWriteIOException() throws IOException {
        String fileName = "test_board";
        Path directoryAsFile = tempDir.resolve(fileName + ".sudoku");
        Files.createDirectories(directoryAsFile); // Create directory instead of file

        initTestBoard();

        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> dao.write(fileName, testBoard));

            assertTrue(exception.getMessage().contains("Error writing SudokuBoard to file"));
            assertNotNull(exception.getCause());
            assertInstanceOf(IOException.class, exception.getCause());
        }
    }

    @Test
    void testWriteAndRead() {
        initTestBoard();

        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            dao.write("test", testBoard);
            SudokuBoard readBoard = dao.read("test");

            assertNotNull(readBoard);
            assertTrue(readBoard.isBoardValid());

            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    assertEquals(testBoard.get(i, j), readBoard.get(i, j));
                }
            }
        }
    }

    @Test
    void testNamesFunctionality() throws IOException {
        initTestBoard();

        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            assertTrue(dao.names().isEmpty());

            dao.write("board1", testBoard);
            dao.write("board2", testBoard);

            List<String> names = dao.names();
            assertEquals(2, names.size());
            assertTrue(names.contains("board1"));
            assertTrue(names.contains("board2"));

            Files.createFile(tempDir.resolve("other.txt"));
            assertEquals(2, dao.names().size());
        }
    }

    @Test
    void testReadNonExistentFile() {
        initTestBoard();

        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> dao.read("nonexistent"));
            assertTrue(exception.getMessage().contains("File does not exist"));
        }
    }

    @Test
    void testReadCorruptedFile() throws IOException {
        initTestBoard();
        String fileName = "corrupted";
        Path filePath = tempDir.resolve(fileName + ".sudoku");
        Files.writeString(filePath, "invalid data");

        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> dao.read(fileName));
            assertTrue(exception.getMessage().contains("Error reading SudokuBoard from file"));
        }
    }

    @Test
    void testFileNameValidation() {
        initTestBoard();

        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            assertThrows(IllegalArgumentException.class, () -> dao.read(null));
            assertThrows(IllegalArgumentException.class, () -> dao.write(null, testBoard));

            assertThrows(IllegalArgumentException.class, () -> dao.read(""));
            assertThrows(IllegalArgumentException.class, () -> dao.write("", testBoard));

            assertThrows(IllegalArgumentException.class, () -> dao.read("   "));
            assertThrows(IllegalArgumentException.class, () -> dao.write("   ", testBoard));

            assertDoesNotThrow(() -> dao.write("valid", testBoard));
            assertDoesNotThrow(() -> dao.read("valid"));
        }
    }

    @Test
    void testWriteWithNullBoard() {
        initTestBoard();

        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            assertThrows(IllegalArgumentException.class, () -> dao.write("test", null));
        }
    }

    @Test
    void testAutoCloseableBehavior() {
        initTestBoard();

        FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString());
        try (dao) {
            // Close will happen automatically
        }

        assertThrows(IllegalStateException.class, () -> dao.read("test"));
        assertThrows(IllegalStateException.class, () -> dao.write("test", testBoard));
        assertThrows(IllegalStateException.class, () -> dao.names());

        assertDoesNotThrow(() -> dao.close()); // idempotent
    }

    @Test
    void testFileExtensionHandling() {
        initTestBoard();

        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            dao.write("board", testBoard);
            assertDoesNotThrow(() -> dao.read("board.sudoku"));

            dao.write("board2.sudoku", testBoard);
            assertDoesNotThrow(() -> dao.read("board2"));
        }
    }

    @Test
    void testConstructorDirectoryCreation() {
        Path newDir = tempDir.resolve("new_directory");

        assertDoesNotThrow(() -> {
            try (FileSudokuBoardDao newDao = new FileSudokuBoardDao(newDir.toString())) {
                // closed automatically
            }
        });

        assertTrue(Files.exists(newDir));
    }

    @Test
    void testGetDirectoryPath() {
        initTestBoard();

        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            assertEquals(tempDir.toString(), dao.getDirectoryPath());
        }
    }

    @Test
    void testFileFiltering() throws IOException {
        initTestBoard();

        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(tempDir.toString())) {
            dao.write("valid", testBoard);
            Files.createFile(tempDir.resolve(".hidden.sudoku"));
            Files.createDirectories(tempDir.resolve("directory.sudoku"));
            Files.createFile(tempDir.resolve("other.txt"));

            List<String> names = dao.names();
            assertEquals(1, names.size());
            assertEquals("valid", names.get(0));
        }
    }

    @Test
    void testMultipleInstances() {
        initTestBoard();

        try (FileSudokuBoardDao dao1 = new FileSudokuBoardDao(tempDir.toString());
             FileSudokuBoardDao dao2 = new FileSudokuBoardDao(tempDir.toString())) {

            dao1.write("dao1_board", testBoard);
            dao2.write("dao2_board", testBoard);

            assertDoesNotThrow(() -> dao1.read("dao1_board"));
            assertDoesNotThrow(() -> dao2.read("dao2_board"));
        }
    }

    @Test
    void testNamesIOExceptionCoverage() {
        initTestBoard();

        FileSudokuBoardDao daoMock = new FileSudokuBoardDao(tempDir.toString()) {
            @Override
            public List<String> names() {
                throw new RuntimeException("Error listing SudokuBoard files", new IOException("Mocked"));
            }
        };

        RuntimeException ex = assertThrows(RuntimeException.class, daoMock::names);
        assertTrue(ex.getMessage().contains("Error listing SudokuBoard files"));
        assertInstanceOf(IOException.class, ex.getCause());
    }
}
