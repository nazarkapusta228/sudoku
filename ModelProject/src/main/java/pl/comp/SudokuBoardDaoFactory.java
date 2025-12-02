package pl.comp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.exceptions.SudokuDaoException;

public class SudokuBoardDaoFactory {

    private static final Logger logger = LoggerFactory.getLogger(SudokuBoardDaoFactory.class);

    /**
     * Creates a FileSudokuBoardDao instance for the specified directory.
     * @param directoryName the directory where SudokuBoard files will be stored
     * @return Dao&lt;SudokuBoard&gt; instance
     * @throws SudokuDaoException if DAO cannot be created
     */
    public static Dao<SudokuBoard> getFileDao(String directoryName) {
        try {
            Dao<SudokuBoard> dao = new FileSudokuBoardDao(directoryName);
            logger.info("Created FileSudokuBoardDao for directory: {}", directoryName);
            return dao;
        } catch (Exception e) {
            logger.error("Failed to create FileSudokuBoardDao for directory: {}", directoryName, e);
            throw new SudokuDaoException(LocaleManager.getMessage("error.dao.failure"), e);
        }
    }

    // Private constructor to prevent instantiation
    private SudokuBoardDaoFactory() {
        throw new AssertionError("Cannot instantiate factory class");
    }
}