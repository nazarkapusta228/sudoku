package pl.comp;

/**
 * Фабрика для створення DAO об'єктів для SudokuBoard.
 */
public class SudokuBoardDaoFactory {
    private static final SudokuSolver DEFAULT_SOLVER = new BacktrackingSudokuSolver();

    /**
     * Приватний конструктор - фабрика не має екземплярів.
     */
    private SudokuBoardDaoFactory() {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }

    /**
     * Створює DAO для роботи з файлами.
     *
     * @param fileName назва файлу для збереження/завантаження
     * @return DAO для роботи з файлами
     */
    public static Dao<SudokuBoard> getFileDao(String fileName) {
        return new FileSudokuBoardDao(fileName);
    }

    /**
     * Створює DAO для роботи з базою даних.
     *
     * @return DAO для роботи з базою даних або null якщо не вдається створити
     */
    public static Dao<SudokuBoard> getDatabaseDao() {
        try {
            return new JdbcSudokuBoardDao(DEFAULT_SOLVER);
        } catch (Exception e) {
            // Краще повертати null або кидати спеціальний виняток
            System.err.println("Warning: Failed to create database DAO: " + e.getMessage());
            return null;
        }
    }

    /**
     * Безпечна версія - повертає null при помилці.
     *
     * @return DAO для роботи з базою даних або null якщо не вдається створити
     */
    public static Dao<SudokuBoard> getDatabaseDaoSafe() {
        try {
            return new JdbcSudokuBoardDao(DEFAULT_SOLVER);
        } catch (Exception e) {
            return null;
        }
    }
}