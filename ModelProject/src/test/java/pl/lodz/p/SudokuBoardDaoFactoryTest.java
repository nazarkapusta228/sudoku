package pl.lodz.p;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SudokuBoardDaoFactoryTest {

    @TempDir
    Path tempDir;

    @Test
    void testPrivateConstructorThrowsException() throws Exception {
        Constructor<SudokuBoardDaoFactory> constructor = SudokuBoardDaoFactory.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        InvocationTargetException exception = assertThrows(InvocationTargetException.class, constructor::newInstance);
        assertInstanceOf(AssertionError.class, exception.getCause());
        assertEquals("Cannot instantiate factory class", exception.getCause().getMessage());
    }

    @Test
    void testGetFileDaoReturnsNonNull() {
        try (Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getFileDao(tempDir.toString())) {
            assertNotNull(dao);
            assertInstanceOf(FileSudokuBoardDao.class, dao);
        }
    }

    @Test
    void testGetFileDaoCanBeUsed() {
        try (Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getFileDao(tempDir.toString())) {
            assertDoesNotThrow(dao::names);
        }
    }

    @Test
    void testGetFileDaoWithDifferentDirectories() {
        Path dir1 = tempDir.resolve("dir1");
        Path dir2 = tempDir.resolve("dir2");

        try (Dao<SudokuBoard> dao1 = SudokuBoardDaoFactory.getFileDao(dir1.toString());
             Dao<SudokuBoard> dao2 = SudokuBoardDaoFactory.getFileDao(dir2.toString())) {

            assertNotNull(dao1);
            assertNotNull(dao2);
            assertNotSame(dao1, dao2);
        }
    }

    @Test
    void testGetFileDaoCreatesDirectoryIfNotExists() {
        Path nonExistentDir = tempDir.resolve("nonexistent");

        try (Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getFileDao(nonExistentDir.toString())) {
            assertTrue(Files.exists(nonExistentDir));
            assertDoesNotThrow(dao::names);
        }
    }

    @Test
    void testMultipleCallsReturnDifferentInstances() {
        try (Dao<SudokuBoard> dao1 = SudokuBoardDaoFactory.getFileDao(tempDir.toString());
             Dao<SudokuBoard> dao2 = SudokuBoardDaoFactory.getFileDao(tempDir.toString())) {

            assertNotNull(dao1);
            assertNotNull(dao2);
            assertNotSame(dao1, dao2);
        }
    }
}
