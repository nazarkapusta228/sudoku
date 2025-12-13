package pl.comp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.MissingResourceException;

import static org.junit.jupiter.api.Assertions.*;

class SudokuBoardDaoFactoryTest {

    @TempDir
    Path tempDir;

    @Test
    void privateConstructor_shouldThrowException() throws Exception {
        Constructor<SudokuBoardDaoFactory> constructor =
                SudokuBoardDaoFactory.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        InvocationTargetException ex =
                assertThrows(InvocationTargetException.class, constructor::newInstance);

        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof RuntimeException
                || ex.getCause() instanceof MissingResourceException);
    }

    @Test
    void getFileDao_shouldReturnFileSudokuBoardDao() {
        try (Dao<SudokuBoard> dao =
                     SudokuBoardDaoFactory.getFileDao(tempDir.toString())) {

            assertNotNull(dao);
            assertInstanceOf(FileSudokuBoardDao.class, dao);
        }
    }

    @Test
    void getFileDao_shouldCreateDirectoryIfNotExists() {
        Path newDir = tempDir.resolve("newDir");
        assertFalse(Files.exists(newDir));

        try (Dao<SudokuBoard> dao =
                     SudokuBoardDaoFactory.getFileDao(newDir.toString())) {

            assertTrue(Files.exists(newDir));
            assertDoesNotThrow(dao::names);
        }
    }

    @Test
    void getFileDao_shouldReturnNewInstanceEveryTime() {
        try (Dao<SudokuBoard> dao1 =
                     SudokuBoardDaoFactory.getFileDao(tempDir.toString());
             Dao<SudokuBoard> dao2 =
                     SudokuBoardDaoFactory.getFileDao(tempDir.toString())) {

            assertNotSame(dao1, dao2);
        }
    }

    @Test
    void daoReturnedByFactory_shouldSupportAutoCloseable() {
        Dao<SudokuBoard> dao =
                SudokuBoardDaoFactory.getFileDao(tempDir.toString());

        assertDoesNotThrow(dao::close);
        assertDoesNotThrow(dao::close);
    }

    @Test
    void multipleFactories_samePath_shouldWorkIndependently() {
        try (Dao<SudokuBoard> dao1 =
                     SudokuBoardDaoFactory.getFileDao(tempDir.toString());
             Dao<SudokuBoard> dao2 =
                     SudokuBoardDaoFactory.getFileDao(tempDir.toString())) {

            assertDoesNotThrow(dao1::names);
            assertDoesNotThrow(dao2::names);
        }
    }
}
