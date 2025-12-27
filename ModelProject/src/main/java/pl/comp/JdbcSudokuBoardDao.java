package pl.comp;

import pl.comp.exceptions.DataAccessException;

import java.net.URL;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * JDBC реалізація Dao для SudokuBoard з використанням PostgreSQL.
 * Компонент реалізує AutoCloseable та має метод finalize() для безпечного
 * звільнення ресурсів.
 */
@SuppressWarnings({"deprecation", "removal"})
public class JdbcSudokuBoardDao implements Dao<SudokuBoard>, AutoCloseable {
    private static final Logger LOGGER = Logger.getLogger(JdbcSudokuBoardDao.class.getName());

    private Connection connection;
    private final SudokuSolver solver;
    private boolean closed = false;

    /**
     * Конструктор для створення DAO з заданим солвером.
     *
     * @param solver солвер для створення нових дошок
     * @throws DataAccessException якщо не вдається підключитися до бази даних
     * @throws IllegalArgumentException якщо solver дорівнює null
     */
    public JdbcSudokuBoardDao(SudokuSolver solver) throws DataAccessException {
        if (solver == null) {
            throw new IllegalArgumentException("Solver cannot be null");
        }
        this.solver = solver;
        this.connection = connectToDatabase();
        this.closed = false;
        LOGGER.info("JdbcSudokuBoardDao created");
    }

    /**
     * Встановлює з'єднання з базою даних PostgreSQL.
     *
     * @return з'єднання з базою даних
     * @throws DataAccessException якщо не вдається підключитися до бази даних
     */
    private Connection connectToDatabase() throws DataAccessException {
        try {
            Properties props = new Properties();

            // Завантажуємо налаштування з файлу
            try (var input = getClass().getClassLoader()
                    .getResourceAsStream("database.properties")) {
                if (input != null) {
                    props.load(input);
                } else {
                    LOGGER.warning("database.properties not found, using default values");
                }
            }

            // Параметри підключення
            String url = props.getProperty("db.url", "jdbc:postgresql://localhost:5432/sudoku_db");
            String user = props.getProperty("db.user", "postgres");
            String password = props.getProperty("db.password", "nazar2007");
            String driver = props.getProperty("db.driver", "org.postgresql.Driver");

            // Завантажуємо драйвер
            Class.forName(driver);

            // Встановлюємо з'єднання
            Connection conn = DriverManager.getConnection(url, user, password);
            conn.setAutoCommit(false); // Вимкнути авто-коміт для транзакцій

            LOGGER.config("Connected to database: " + url);
            return conn;

        } catch (ClassNotFoundException e) {
            throw new DataAccessException("database.driver.not.found", e, e.getMessage());
        } catch (SQLException e) {
            throw new DataAccessException("database.connection.failed", e, e.getMessage());
        } catch (Exception e) {
            throw new DataAccessException("database.connection.error", e);
        }
    }

    /**
     * Починає нову транзакцію.
     *
     * @throws SQLException якщо виникає помилка SQL
     */
    private void beginTransaction() throws SQLException {
        if (connection.getAutoCommit()) {
            connection.setAutoCommit(false);
        }
    }

    /**
     * Фіксує транзакцію.
     *
     * @throws SQLException якщо виникає помилка SQL
     */
    private void commitTransaction() throws SQLException {
        connection.commit();
        // НЕ вмикаємо автокоміт тут - залишаємо як було
    }

    /**
     * Відкатує транзакцію.
     *
     * @throws SQLException якщо виникає помилка SQL
     */
    private void rollbackTransaction() throws SQLException {
        if (!connection.getAutoCommit()) {
            connection.rollback();
        }
    }

    @Override
    public SudokuBoard read(String boardName) throws DataAccessException {
        validateBoardName(boardName);
        checkIfClosed();

        PreparedStatement boardStmt = null;
        PreparedStatement fieldsStmt = null;
        ResultSet boardRs = null;
        ResultSet fieldsRs = null;

        try {
            beginTransaction();

            // 1. Знаходимо ID дошки за назвою
            String boardQuery = "SELECT id FROM sudoku_boards WHERE name = ?";
            boardStmt = connection.prepareStatement(boardQuery);
            boardStmt.setString(1, boardName);
            boardRs = boardStmt.executeQuery();

            if (!boardRs.next()) {
                throw new DataAccessException("database.board.not.found", boardName);
            }

            int boardId = boardRs.getInt("id");
            LOGGER.fine("Found board ID: " + boardId + " for name: " + boardName);

            // 2. Завантажуємо всі поля цієї дошки
            String fieldsQuery = """
                SELECT row_position, col_position, value, is_editable 
                FROM sudoku_fields 
                WHERE board_id = ? 
                ORDER BY row_position, col_position
                """;
            fieldsStmt = connection.prepareStatement(fieldsQuery);
            fieldsStmt.setInt(1, boardId);
            fieldsRs = fieldsStmt.executeQuery();

            // 3. Створюємо нову дошку
            SudokuBoard board = new SudokuBoard(solver);

            // 4. Заповнюємо дошку значеннями з бази
            int fieldCount = 0;
            while (fieldsRs.next()) {
                int row = fieldsRs.getInt("row_position");
                int col = fieldsRs.getInt("col_position");
                int value = fieldsRs.getInt("value");
                boolean editable = fieldsRs.getBoolean("is_editable");

                if (fieldsRs.wasNull()) {
                    value = 0;
                }

                board.set(row, col, value);
                fieldCount++;
            }

            if (fieldCount != 81) {
                LOGGER.warning("Loaded " + fieldCount + " fields instead of 81 for board: " + boardName);
            }

            commitTransaction();
            LOGGER.info("Successfully loaded board from database: " + boardName);
            return board;

        } catch (SQLException e) {
            try {
                rollbackTransaction();
                LOGGER.warning("Transaction rolled back for read: " + boardName);
            } catch (SQLException rollbackEx) {
                LOGGER.severe("Failed to rollback transaction: " + rollbackEx.getMessage());
            }
            throw new DataAccessException("database.read.failed", e, boardName);
        } finally {
            closeResources(fieldsRs, fieldsStmt);
            closeResources(boardRs, boardStmt);
        }
    }

    @Override
    public void write(String boardName, SudokuBoard board) throws DataAccessException {
        validateBoardName(boardName);
        if (board == null) {
            throw new IllegalArgumentException("Board cannot be null");
        }
        checkIfClosed();

        PreparedStatement insertBoardStmt = null;
        PreparedStatement insertFieldStmt = null;
        ResultSet generatedKeys = null;

        try {
            beginTransaction();

            // 1. Вставляємо або оновлюємо запис про дошку
            String insertBoardQuery = """
                INSERT INTO sudoku_boards (name) 
                VALUES (?) 
                ON CONFLICT (name) DO UPDATE 
                SET name = EXCLUDED.name 
                RETURNING id
                """;
            insertBoardStmt = connection.prepareStatement(insertBoardQuery,
                    Statement.RETURN_GENERATED_KEYS);
            insertBoardStmt.setString(1, boardName);
            insertBoardStmt.executeUpdate();

            generatedKeys = insertBoardStmt.getGeneratedKeys();
            if (!generatedKeys.next()) {
                throw new DataAccessException("database.board.id.failed");
            }
            int boardId = generatedKeys.getInt(1);
            LOGGER.fine("Board ID for '" + boardName + "': " + boardId);

            // 2. Видаляємо старі поля цієї дошки
            String deleteFieldsQuery = "DELETE FROM sudoku_fields WHERE board_id = ?";
            try (PreparedStatement deleteStmt = connection.prepareStatement(deleteFieldsQuery)) {
                deleteStmt.setInt(1, boardId);
                int deletedCount = deleteStmt.executeUpdate();
                if (deletedCount > 0) {
                    LOGGER.fine("Deleted " + deletedCount + " old fields for board: " + boardName);
                }
            }

            // 3. Вставляємо всі 81 нових полів
            String insertFieldQuery = """
                INSERT INTO sudoku_fields 
                (board_id, row_position, col_position, value, is_editable) 
                VALUES (?, ?, ?, ?, ?)
                """;
            insertFieldStmt = connection.prepareStatement(insertFieldQuery);

            for (int row = 0; row < 9; row++) {
                for (int col = 0; col < 9; col++) {
                    int value = board.get(row, col);
                    // Визначаємо, чи поле можна редагувати
                    final boolean editable = (value == 0);

                    insertFieldStmt.setInt(1, boardId);
                    insertFieldStmt.setInt(2, row);
                    insertFieldStmt.setInt(3, col);

                    if (value == 0) {
                        insertFieldStmt.setNull(4, Types.INTEGER);
                    } else {
                        insertFieldStmt.setInt(4, value);
                    }

                    insertFieldStmt.setBoolean(5, editable);
                    insertFieldStmt.addBatch();
                }
            }

            int[] batchResults = insertFieldStmt.executeBatch();
            LOGGER.fine("Inserted " + batchResults.length + " fields for board: " + boardName);

            commitTransaction();
            LOGGER.info("Successfully saved board to database: " + boardName);

        } catch (SQLException e) {
            try {
                rollbackTransaction();
                LOGGER.warning("Transaction rolled back for write: " + boardName);
            } catch (SQLException rollbackEx) {
                LOGGER.severe("Failed to rollback transaction: " + rollbackEx.getMessage());
            }
            throw new DataAccessException("database.write.failed", e, boardName);
        } finally {
            closeResources(generatedKeys, insertBoardStmt);
            closeResources(null, insertFieldStmt);
        }
    }

    @Override
    public List<String> names() throws DataAccessException {
        checkIfClosed();

        List<String> boardNames = new ArrayList<>();
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            String query = "SELECT name FROM sudoku_boards ORDER BY LOWER(name)";
            stmt = connection.prepareStatement(query);
            rs = stmt.executeQuery();

            while (rs.next()) {
                boardNames.add(rs.getString("name"));
            }

            LOGGER.info("Retrieved " + boardNames.size() + " board names from database");
            return boardNames;

        } catch (SQLException e) {
            throw new DataAccessException("database.names.failed", e);
        } finally {
            closeResources(rs, stmt);
        }
    }

    @Override
    public void close() throws DataAccessException {
        if (!closed) {
            try {
                if (connection != null && !connection.isClosed()) {
                    // Встановлюємо autocommit true перед закриттям
                    connection.setAutoCommit(true);
                    connection.close();
                    LOGGER.info("Database connection closed explicitly");
                }
                closed = true;
            } catch (SQLException e) {
                throw new DataAccessException("database.close.failed", e);
            }
        }
    }

    /**
     * Фіналізатор для безпечного закриття ресурсів.
     * Викликається збирачем сміття, якщо close() не був викликаний явно.
     *
     * @throws Throwable якщо виникає помилка під час закриття
     * @deprecated З Java 9 метод finalize() deprecated,
     *     але завдання вимагає його реалізації. У реальних проектах
     *     використовуйте try-with-resources або Cleaner API.
     */
    @SuppressWarnings("checkstyle:com.puppycrawl.tools.checkstyle.checks.coding.NoFinalizerCheck")
    @Override
    @Deprecated
    protected void finalize() throws Throwable {
        try {
            if (!closed && connection != null && !connection.isClosed()) {
                LOGGER.warning("Resources not closed properly! Closing in finalize()");
                connection.setAutoCommit(true);
                connection.close();
            }
        } catch (Exception e) {
            LOGGER.severe("Error in finalize(): " + e.getMessage());
        } finally {
            super.finalize();
        }
    }

    // ========== ДОПОМІЖНІ МЕТОДИ ==========

    /**
     * Перевіряє, чи назва дошки валідна.
     *
     * @param boardName назва дошки
     * @throws IllegalArgumentException якщо назва null або порожня
     */
    private void validateBoardName(String boardName) {
        if (boardName == null || boardName.trim().isEmpty()) {
            throw new IllegalArgumentException("Board name cannot be null or empty");
        }
    }

    /**
     * Перевіряє, чи DAO не закритий.
     *
     * @throws DataAccessException якщо DAO закритий
     */
    private void checkIfClosed() throws DataAccessException {
        if (closed) {
            throw new DataAccessException("database.dao.closed");
        }
    }

    /**
     * Безпечно закриває ресурси бази даних.
     *
     * @param rs ResultSet для закриття
     * @param stmt Statement для закриття
     */
    private void closeResources(ResultSet rs, Statement stmt) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                LOGGER.warning("Failed to close ResultSet: " + e.getMessage());
            }
        }

        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                LOGGER.warning("Failed to close Statement: " + e.getMessage());
            }
        }
    }

    /**
     * Перевіряє, чи DAO закритий.
     *
     * @return true якщо DAO закритий, false якщо ні
     */
    public boolean isClosed() {
        return closed;
    }

    /**
     * Перевіряє, чи з'єднання з базою даних активне.
     *
     * @return true якщо з'єднання активне, false якщо ні
     * @throws DataAccessException якщо не вдається перевірити з'єднання
     */
    public boolean isConnectionValid() throws DataAccessException {
        if (closed || connection == null) {
            return false;
        }

        try {
            return connection.isValid(2);
        } catch (SQLException e) {
            throw new DataAccessException("database.connection.check.failed", e);
        }
    }

    /**
     * Видаляє дошку з бази даних.
     *
     * @param boardName назва дошки для видалення
     * @throws DataAccessException якщо не вдається видалити дошку
     */
    public void delete(String boardName) throws DataAccessException {
        validateBoardName(boardName);
        checkIfClosed();

        PreparedStatement deleteStmt = null;

        try {
            beginTransaction();

            String findQuery = "SELECT id FROM sudoku_boards WHERE name = ?";
            try (PreparedStatement findStmt = connection.prepareStatement(findQuery)) {
                findStmt.setString(1, boardName);
                try (ResultSet rs = findStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new DataAccessException("database.board.not.found", boardName);
                    }
                    int boardId = rs.getInt("id");

                    String deleteFieldsQuery = "DELETE FROM sudoku_fields WHERE board_id = ?";
                    try (PreparedStatement deleteFieldsStmt = connection.prepareStatement(deleteFieldsQuery)) {
                        deleteFieldsStmt.setInt(1, boardId);
                        deleteFieldsStmt.executeUpdate();
                    }

                    String deleteBoardQuery = "DELETE FROM sudoku_boards WHERE id = ?";
                    deleteStmt = connection.prepareStatement(deleteBoardQuery);
                    deleteStmt.setInt(1, boardId);
                    int rowsDeleted = deleteStmt.executeUpdate();

                    if (rowsDeleted == 1) {
                        commitTransaction();
                        LOGGER.info("Successfully deleted board: " + boardName);
                    } else {
                        rollbackTransaction();
                        throw new DataAccessException("database.delete.failed", boardName);
                    }
                }
            }

        } catch (SQLException e) {
            try {
                rollbackTransaction();
            } catch (SQLException rollbackEx) {
                LOGGER.severe("Failed to rollback transaction: " + rollbackEx.getMessage());
            }
            throw new DataAccessException("database.delete.failed", e, boardName);
        } finally {
            closeResources(null, deleteStmt);
        }
    }
}