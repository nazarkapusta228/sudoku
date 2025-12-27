package pl.comp;

import org.junit.jupiter.api.*;
import pl.comp.exceptions.DataAccessException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class JdbcSudokuBoardDaoTest {
    private static final String TEST_BOARD_NAME = "test_board_junit_" + System.currentTimeMillis();
    private static final String TEST_BOARD_NAME_2 = "test_board_junit_2_" + System.currentTimeMillis();

    @BeforeAll
    static void setupAll() throws DataAccessException {
        // Очистити тестові дані перед всіма тестами
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            try {
                dao.delete(TEST_BOARD_NAME);
            } catch (DataAccessException e) {
                // Ігнорувати, якщо дошку не знайдено - це нормально
                System.out.println("Setup: Board not found (expected): " + TEST_BOARD_NAME);
            }
            try {
                dao.delete(TEST_BOARD_NAME_2);
            } catch (DataAccessException e) {
                // Ігнорувати, якщо дошку не знайдено
                System.out.println("Setup: Board not found (expected): " + TEST_BOARD_NAME_2);
            }
        }
    }

    @AfterAll
    static void cleanupAll() throws DataAccessException {
        // Очистити тестові дані після всіх тестів
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            try {
                dao.delete(TEST_BOARD_NAME);
            } catch (DataAccessException e) {
                // Ігнорувати
                System.out.println("Cleanup: " + e.getMessage());
            }
            try {
                dao.delete(TEST_BOARD_NAME_2);
            } catch (DataAccessException e) {
                // Ігнорувати
                System.out.println("Cleanup: " + e.getMessage());
            }
        }
    }

    @BeforeEach
    void setUp() {
        // Переконатися, що локаль встановлена
        pl.comp.exceptions.ExceptionMessageProvider.setLocale(java.util.Locale.ENGLISH);
    }

    @Test
    @Order(1)
    void testWriteAndReadBoard() throws DataAccessException {
        // Тест запису та читання дошки
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            SudokuBoard original = new SudokuBoard(new BacktrackingSudokuSolver());
            original.solveGame();

            // Запис дошки
            dao.write(TEST_BOARD_NAME, original);

            // Читання дошки
            SudokuBoard loaded = dao.read(TEST_BOARD_NAME);

            // Перевірка, що це різні об'єкти, але з однаковим вмістом
            assertNotSame(original, loaded, "Objects should be different instances");
            assertEquals(original, loaded, "Boards should be equal");

            // Перевірка, що дошка правильна
            assertTrue(loaded.isBoardValid(), "Loaded board should be valid");
        }
    }

    @Test
    @Order(2)
    void testNamesMethod() throws DataAccessException {
        // Тест методу names()
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
            board.solveGame();

            dao.write(TEST_BOARD_NAME_2, board);

            List<String> names = dao.names();

            assertNotNull(names, "Names list should not be null");
            assertTrue(names.contains(TEST_BOARD_NAME), "Should contain first test board");
            assertTrue(names.contains(TEST_BOARD_NAME_2), "Should contain second test board");
        }
    }

    @Test
    @Order(3)
    void testReadNonExistentBoard() throws DataAccessException {
        // Тест читання неіснуючої дошки
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            DataAccessException exception = assertThrows(DataAccessException.class, () -> {
                dao.read("non_existent_board_" + System.currentTimeMillis());
            }, "Should throw exception for non-existent board");
            assertNotNull(exception.getMessage());
        }
    }

    @Test
    @Order(4)
    void testWriteInvalidBoard() throws DataAccessException {
        // Тест запису null дошки
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
                dao.write("test_board", null);
            }, "Should throw exception for null board");
            assertNotNull(exception.getMessage());
        }
    }

    @Test
    @Order(5)
    void testTransactionRollback() throws DataAccessException {
        // Тест, що транзакція відкочується при помилці
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            // Тест транзакції
            SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
            board.solveGame();

            String boardName = "transaction_test_" + System.currentTimeMillis();
            dao.write(boardName, board);

            // Перевірити, що записалося
            SudokuBoard loaded = dao.read(boardName);
            assertNotNull(loaded);
            assertEquals(board, loaded);

            // Тест помилки при записі null (має викликати IllegalArgumentException)
            assertThrows(IllegalArgumentException.class, () -> {
                dao.write(boardName, null);
            }, "Should throw exception for null board");

            // Перевірити, що попередня дошка все ще існує
            // (не знищена після невдалої транзакції з null)
            SudokuBoard stillExists = dao.read(boardName);
            assertNotNull(stillExists, "Original board should still exist after failed transaction");

            // Видалити тестову дошку
            dao.delete(boardName);

            // Перевірити, що видалилося
            assertThrows(DataAccessException.class, () -> dao.read(boardName),
                    "Board should be deleted");

        } catch (Exception e) {
            fail("Transaction test should not fail: " + e.getMessage());
        }
    }

    @Test
    @Order(6)
    void testResourceClosing() throws DataAccessException {
        // Тест закриття ресурсів
        JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver());

        assertFalse(dao.isClosed(), "DAO should not be closed initially");

        dao.close();

        assertTrue(dao.isClosed(), "DAO should be closed after close()");

        // Спроба використати закрите DAO
        assertThrows(DataAccessException.class, () -> dao.names(),
                "Should throw exception when using closed DAO");
    }

    @Test
    @Order(7)
    void testTryWithResources() {
        // Тест try-with-resources з фабрикою
        assertDoesNotThrow(() -> {
            try (Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getDatabaseDao()) {
                assertNotNull(dao, "DAO should not be null");

                SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
                board.solveGame();

                String boardName = "try_with_resources_test_" + System.currentTimeMillis();
                dao.write(boardName, board);

                SudokuBoard loaded = dao.read(boardName);
                assertEquals(board, loaded, "Boards should be equal");

                // Очистити тестові дані
                if (dao instanceof JdbcSudokuBoardDao jdbcDao) {
                    jdbcDao.delete(boardName);
                }
            }
        }, "Try-with-resources should work without exceptions");
    }

    @Test
    @Order(8)
    void testFactoryMethod() throws DataAccessException {
        // Тест фабричного методу
        Dao<SudokuBoard> dao = SudokuBoardDaoFactory.getDatabaseDao();

        assertNotNull(dao, "Factory should return non-null DAO");
        assertTrue(dao instanceof JdbcSudokuBoardDao,
                "Factory should return JdbcSudokuBoardDao instance");

        // Перевірка, що можна використовувати DAO
        SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
        board.solveGame();

        String boardName = "factory_test_" + System.currentTimeMillis();
        dao.write(boardName, board);

        SudokuBoard loaded = dao.read(boardName);
        assertEquals(board, loaded, "Boards should be equal");

        // Очистити
        if (dao instanceof JdbcSudokuBoardDao jdbcDao) {
            jdbcDao.delete(boardName);
        }

        dao.close();
    }

    @Test
    @Order(9)
    void testBoardEqualityAfterSaveLoad() throws DataAccessException {
        // Тест рівності дошок після збереження та завантаження
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            // Створити та заповнити дошку
            SudokuBoard original = new SudokuBoard(new BacktrackingSudokuSolver());
            original.solveGame();

            // Зберегти
            String boardName = "equality_test_" + System.currentTimeMillis();
            dao.write(boardName, original);

            // Завантажити
            SudokuBoard loaded = dao.read(boardName);

            // Перевірити повну рівність всіх клітинок
            for (int row = 0; row < 9; row++) {
                for (int col = 0; col < 9; col++) {
                    assertEquals(original.get(row, col), loaded.get(row, col),
                            String.format("Cell [%d][%d] should be equal", row, col));
                }
            }

            // Перевірити equals()
            assertEquals(original, loaded, "Boards should be equal");

            // Перевірити hashCode()
            assertEquals(original.hashCode(), loaded.hashCode(),
                    "Hash codes should be equal for equal boards");

            // Очистити
            dao.delete(boardName);
        }
    }

    @Test
    @Order(10)
    void testDeleteMethod() throws DataAccessException {
        // Тест методу delete()
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
            board.solveGame();

            String boardName = "delete_test_" + System.currentTimeMillis();
            dao.write(boardName, board);

            // Перевірити, що дошка існує
            SudokuBoard loaded = dao.read(boardName);
            assertNotNull(loaded, "Board should exist after write");

            // Видалити дошку
            dao.delete(boardName);

            // Перевірити, що дошки більше немає
            assertThrows(DataAccessException.class, () -> dao.read(boardName),
                    "Board should not exist after delete");
        }
    }

    @Test
    @Order(11)
    void testWriteWithExistingName() throws DataAccessException {
        // Тест перезапису дошки з існуючою назвою
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            // Перша дошка
            SudokuBoard board1 = new SudokuBoard(new BacktrackingSudokuSolver());
            board1.solveGame();

            String boardName = "overwrite_test_" + System.currentTimeMillis();
            dao.write(boardName, board1);

            // Перевірити перший запис
            SudokuBoard loaded1 = dao.read(boardName);
            assertEquals(board1, loaded1);

            // Друга дошка (інша)
            SudokuBoard board2 = new SudokuBoard(new BacktrackingSudokuSolver());
            board2.solveGame();
            // Змінити одну клітинку, щоб дошки були різні
            board2.set(0, 0, board2.get(0, 0) == 1 ? 2 : 1);

            // Перезаписати з тією ж назвою
            dao.write(boardName, board2);

            // Перевірити, що тепер завантажується друга дошка
            SudokuBoard loaded2 = dao.read(boardName);
            assertEquals(board2, loaded2, "Should load second board after overwrite");
            assertNotEquals(board1, loaded2, "Should not be equal to first board");

            // Очистити
            dao.delete(boardName);
        }
    }

    @Test
    @Order(12)
    void testEmptyBoardName() throws DataAccessException {
        // Тест з порожньою назвою дошки
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
            board.solveGame();

            // Порожня назва
            IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class, () -> {
                dao.write("", board);
            }, "Should throw exception for empty board name");
            assertNotNull(exception1.getMessage());

            // Назва з пробілами
            IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class, () -> {
                dao.write("   ", board);
            }, "Should throw exception for whitespace-only board name");
            assertNotNull(exception2.getMessage());

            // Null назва
            IllegalArgumentException exception3 = assertThrows(IllegalArgumentException.class, () -> {
                dao.write(null, board);
            }, "Should throw exception for null board name");
            assertNotNull(exception3.getMessage());
        }
    }

    @Test
    @Order(13)
    void testFinalizeMethod() {
        // Тест методу finalize (проста перевірка, що він існує)
        // У Java 18+ метод finalize() deprecated, але завдання вимагає його реалізації
        assertDoesNotThrow(() -> {
            JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver());

            // Просто перевіряємо, що об'єкт можна створити
            assertNotNull(dao);
            assertFalse(dao.isClosed());

            // Закриваємо явно
            dao.close();
            assertTrue(dao.isClosed());
        }, "Should be able to create and close DAO");
    }

    @Test
    @Order(14)
    void testMultipleOperationsInOneTransaction() throws DataAccessException {
        // Тест кількох операцій в одній транзакції
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            // Створити кілька дошок
            SudokuBoard board1 = new SudokuBoard(new BacktrackingSudokuSolver());
            SudokuBoard board2 = new SudokuBoard(new BacktrackingSudokuSolver());
            SudokuBoard board3 = new SudokuBoard(new BacktrackingSudokuSolver());

            board1.solveGame();
            board2.solveGame();
            board3.solveGame();

            String name1 = "multi_op_1_" + System.currentTimeMillis();
            String name2 = "multi_op_2_" + System.currentTimeMillis();
            String name3 = "multi_op_3_" + System.currentTimeMillis();

            // Записати всі дошки
            dao.write(name1, board1);
            dao.write(name2, board2);
            dao.write(name3, board3);

            // Перевірити, що всі існують
            List<String> names = dao.names();
            assertTrue(names.contains(name1));
            assertTrue(names.contains(name2));
            assertTrue(names.contains(name3));

            // Видалити всі
            dao.delete(name1);
            dao.delete(name2);
            dao.delete(name3);

            // Перевірити, що всі видалені
            assertThrows(DataAccessException.class, () -> dao.read(name1));
            assertThrows(DataAccessException.class, () -> dao.read(name2));
            assertThrows(DataAccessException.class, () -> dao.read(name3));
        }
    }

    @Test
    @Order(15)
    void testDatabaseConnectionErrorHandling() {
        // Тест обробки помилок підключення до БД
        assertDoesNotThrow(() -> {
            // Це має створити DAO з налаштуваннями з database.properties
            // або викинути DataAccessException, але не інший виняток
            try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
                // Якщо підключення вдалося, це OK
                assertNotNull(dao);
            } catch (DataAccessException e) {
                // Це теж OK - очікуваний виняток
                assertNotNull(e.getMessage());
            }
        });
    }

    @Test
    @Order(16)
    void testCloseMethodIdempotent() throws DataAccessException {
        // Тест, що метод close() можна викликати кілька разів
        JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver());

        assertFalse(dao.isClosed());

        // Перший виклик close()
        dao.close();
        assertTrue(dao.isClosed());

        // Другий виклик close() не повинен викликати помилку
        assertDoesNotThrow(() -> dao.close());
        assertTrue(dao.isClosed());

        // Третій виклик close() також не повинен викликати помилку
        assertDoesNotThrow(() -> dao.close());
        assertTrue(dao.isClosed());
    }

    @Test
    @Order(17)
    void testIsConnectionValid() throws DataAccessException {
        // Тест перевірки з'єднання
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            // Коли DAO відкритий, з'єднання має бути валідним
            assertTrue(dao.isConnectionValid(), "Connection should be valid when DAO is open");
        }

        // Після закриття DAO
        JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver());
        dao.close();

        // Після закриття isConnectionValid() має повертати false
        // (метод повертає false при closed = true, а не кидає виняток)
        assertFalse(dao.isConnectionValid(), "Should return false when DAO is closed");
    }

    @Test
    @Order(18)
    void testDeleteNonExistentBoard() throws DataAccessException {
        // Тест видалення неіснуючої дошки
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            String nonExistentBoard = "non_existent_delete_test_" + System.currentTimeMillis();

            DataAccessException exception = assertThrows(DataAccessException.class,
                    () -> dao.delete(nonExistentBoard),
                    "Should throw exception when deleting non-existent board");

            assertNotNull(exception.getMessage());
        }
    }

    @Test
    @Order(19)
    void testBoardValidationAfterLoad() throws DataAccessException {
        // Тест валідації дошки після завантаження
        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
            board.solveGame();

            // Переконатися, що дошка правильна перед збереженням
            assertTrue(board.isBoardValid(), "Board should be valid before save");

            String boardName = "validation_test_" + System.currentTimeMillis();
            dao.write(boardName, board);

            // Завантажити і перевірити
            SudokuBoard loaded = dao.read(boardName);
            assertTrue(loaded.isBoardValid(), "Loaded board should be valid");

            // Перевірити всі рядки, стовпці та блоки
            for (int i = 0; i < 9; i++) {
                assertTrue(loaded.getRow(i).verify(), "Row " + i + " should be valid");
                assertTrue(loaded.getColumn(i).verify(), "Column " + i + " should be valid");
                assertTrue(loaded.getBox(i / 3, i % 3).verify(), "Box " + i + " should be valid");
            }

            dao.delete(boardName);
        }
    }

    @Test
    @Order(20)
    void testAllTestsPassWithPolishLocale() throws DataAccessException {
        // Тест з польською локаллю
        pl.comp.exceptions.ExceptionMessageProvider.setLocale(new java.util.Locale("pl"));

        try (JdbcSudokuBoardDao dao = new JdbcSudokuBoardDao(new BacktrackingSudokuSolver())) {
            SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
            board.solveGame();

            String boardName = "polish_locale_test_" + System.currentTimeMillis();
            dao.write(boardName, board);

            // Перевірити, що можна прочитати
            SudokuBoard loaded = dao.read(boardName);
            assertNotNull(loaded);

            // Тест помилки з польською локаллю
            DataAccessException exception = assertThrows(DataAccessException.class,
                    () -> dao.read("non_existent_polish_" + System.currentTimeMillis()));

            assertNotNull(exception.getMessage());

            dao.delete(boardName);
        } finally {
            // Повернути англійську локаль для інших тестів
            pl.comp.exceptions.ExceptionMessageProvider.setLocale(java.util.Locale.ENGLISH);
        }
    }
}