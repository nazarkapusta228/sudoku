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
        // Get the private constructor using reflection
        Constructor<SudokuBoardDaoFactory> constructor = SudokuBoardDaoFactory.class.getDeclaredConstructor();

        // Make the private constructor accessible
        constructor.setAccessible(true);

        // Try to instantiate and verify it throws the expected exception
        InvocationTargetException exception = assertThrows(InvocationTargetException.class, constructor::newInstance);

        // The actual AssertionError is wrapped in InvocationTargetException
        assertInstanceOf(AssertionError.class, exception.getCause());
        assertEquals("Cannot instantiate factory class", exception.getCause().getMessage());
    }

    @Test
    void testGetFileDaoReturnsNonNull() {
        // When
        Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getFileDao(tempDir.toString());

        // Then
        assertNotNull(dao);
        assertInstanceOf(FileSudokuBoardDao.class, dao);
    }

    @Test
    void testGetFileDaoCanBeUsed() {
        // Given
        Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getFileDao(tempDir.toString());

        // When & Then - Should be able to use the dao
        assertDoesNotThrow(() -> {
            dao.names(); // Should not throw for new directory
        });
    }

    @Test
    void testGetFileDaoWithDifferentDirectories() {
        // When
        Dao<SudokuBoard> dao1 = SudokuBoardDaoFactory.getFileDao(tempDir.resolve("dir1").toString());
        Dao<SudokuBoard> dao2 = SudokuBoardDaoFactory.getFileDao(tempDir.resolve("dir2").toString());

        // Then
        assertNotNull(dao1);
        assertNotNull(dao2);
        assertNotSame(dao1, dao2);
    }

    @Test
    void testGetFileDaoCreatesDirectoryIfNotExists() {
        // Given - a non-existent directory
        Path nonExistentDir = tempDir.resolve("nonexistent");

        // When
        Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getFileDao(nonExistentDir.toString());

        // Then - directory should be created and dao should work
        assertTrue(Files.exists(nonExistentDir));
        assertDoesNotThrow(() -> dao.names());
    }

    @Test
    void testMultipleCallsReturnDifferentInstances() {
        // When
        Dao<SudokuBoard> dao1 = SudokuBoardDaoFactory.getFileDao(tempDir.toString());
        Dao<SudokuBoard> dao2 = SudokuBoardDaoFactory.getFileDao(tempDir.toString());

        // Then
        assertNotNull(dao1);
        assertNotNull(dao2);
        assertNotSame(dao1, dao2); // Should be different instances
    }
}