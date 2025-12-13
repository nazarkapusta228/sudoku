package pl.comp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.exceptions.GameException;

public class SudokuBoardDaoFactory {

    private static final Logger logger = LoggerFactory.getLogger(SudokuBoardDaoFactory.class);

    /**
     * Creates a FileSudokuBoardDao instance for the specified directory.
     * @param directoryName the directory where SudokuBoard files will be stored
     * @return Dao{@link SudokuBoard} instance
     **/
    public static Dao<SudokuBoard> getFileDao(String directoryName) {
        logger.info("Creating FileSudokuBoardDao for directory: {}", directoryName);
        return new FileSudokuBoardDao(directoryName);
    }

    // Private constructor to prevent instantiation
    private SudokuBoardDaoFactory() {
        logger.error("Attempted to instantiate SudokuBoardDaoFactory");
        throw new GameException("Cannot instantiate factory class");
    }
}