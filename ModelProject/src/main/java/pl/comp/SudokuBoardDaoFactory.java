package pl.comp;

public class SudokuBoardDaoFactory {
    private static final SudokuSolver DEFAULT_SOLVER = new BacktrackingSudokuSolver();


    private SudokuBoardDaoFactory() {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }


    public static Dao<SudokuBoard> getFileDao(String fileName) {
        return new FileSudokuBoardDao(fileName);
    }


    public static Dao<SudokuBoard> getDatabaseDao() {
        try {
            return new JdbcSudokuBoardDao(DEFAULT_SOLVER);
        } catch (Exception e) {
            // Краще повертати null або кидати спеціальний виняток
            System.err.println("Warning: Failed to create database DAO: " + e.getMessage());
            return null;
        }
    }


    public static Dao<SudokuBoard> getDatabaseDaoSafe() {
        try {
            return new JdbcSudokuBoardDao(DEFAULT_SOLVER);
        } catch (Exception e) {
            return null;
        }
    }
}