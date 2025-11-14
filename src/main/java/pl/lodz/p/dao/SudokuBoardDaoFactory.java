package pl.lodz.p.dao;

import pl.lodz.p.SudokuBoard;

public class SudokuBoardDaoFactory {

    /**
     * Creates a FileSudokuBoardDao instance for the specified directory.
     * @param directoryName the directory where SudokuBoard files will be stored
     * @return Dao{@link SudokuBoard} instance
     **/
    public static Dao<SudokuBoard> getFileDao(String directoryName) {
        return new FileSudokuBoardDao(directoryName);
    }

    // Private constructor to prevent instantiation
    private SudokuBoardDaoFactory() {
        throw new AssertionError("Cannot instantiate factory class");
    }
}