package pl.lodz.p;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class SudokuVerifierMethodsTest {

    private SudokuRow row1;
    private SudokuRow row2;
    private SudokuRow row3;
    private SudokuColumn column1;
    private SudokuColumn column2;
    private SudokuColumn column3;
    private SudokuBox box1;
    private SudokuBox box2;
    private SudokuBox box3;

    @BeforeEach
    void setUp() {
        List<SudokuField> fields1 = IntStream.range(0, 9)
                .mapToObj(i -> new SudokuField())
                .collect(Collectors.toList());

        List<SudokuField> fields2 = IntStream.range(0, 9)
                .mapToObj(i -> new SudokuField())
                .collect(Collectors.toList());

        List<SudokuField> fields3 = IntStream.range(0, 9)
                .mapToObj(i -> {
                    SudokuField f = new SudokuField();
                    f.setFieldValue(1);
                    return f;
                })
                .collect(Collectors.toList());

        // Ініціалізація рядків
        row1 = new SudokuRow(fields1);
        row2 = new SudokuRow(fields2);
        row3 = new SudokuRow(fields3);

        // Ініціалізація колонок
        column1 = new SudokuColumn(fields1);
        column2 = new SudokuColumn(fields2);
        column3 = new SudokuColumn(fields3);

        // Ініціалізація боксів
        box1 = new SudokuBox(fields1);
        box2 = new SudokuBox(fields2);
        box3 = new SudokuBox(fields3);
    }

    @Test
    void equalsShouldWorkCorrectlyForRows() {
        // два об'єкти з однаковими значеннями мають бути рівні
        assertEquals(row1, row2);

        // різні значення => не рівні
        assertNotEquals(row3, row1);

        // об'єкт має бути рівний самому собі
        assertEquals(row1, row1);

        // перевірка null
        assertNotEquals(row1, null);

        // перевірка об'єкта іншого типу
        assertNotEquals(row1, "some string");
    }

    @Test
    void equalsShouldWorkCorrectlyForColumns() {
        // два об'єкти з однаковими значеннями мають бути рівні
        assertEquals(column1, column2);

        // різні значення => не рівні
        assertNotEquals(column3, column1);

        // об'єкт має бути рівний самому собі
        assertEquals(column1, column1);

        // перевірка null
        assertNotEquals(column1, null);

        // перевірка об'єкта іншого типу
        assertNotEquals(column1, "some string");
    }

    @Test
    void equalsShouldWorkCorrectlyForBoxes() {
        // два об'єкти з однаковими значеннями мають бути рівні
        assertEquals(box1, box2);

        // різні значення => не рівні
        assertNotEquals(box3, box1);

        // об'єкт має бути рівний самому собі
        assertEquals(box1, box1);

        // перевірка null
        assertNotEquals(box1, null);

        // перевірка об'єкта іншого типу
        assertNotEquals(box1, "some string");
    }

    @Test
    void differentTypesShouldNotBeEqual() {
        // Різні типи не повинні бути рівні навіть з однаковими полями
        assertNotEquals(row1, column1);
        assertNotEquals(row1, box1);
        assertNotEquals(column1, box1);
        assertNotEquals(row1, new SudokuField());
    }

    @Test
    void hashCodeShouldBeConsistentWithEqualsForRows() {
        assertEquals(row1.hashCode(), row2.hashCode()); // однакові об'єкти => однаковий hashCode
        assertNotEquals(row1.hashCode(), row3.hashCode()); // різні об'єкти => різні hashCode
    }

    @Test
    void hashCodeShouldBeConsistentWithEqualsForColumns() {
        assertEquals(column1.hashCode(), column2.hashCode()); // однакові об'єкти => однаковий hashCode
        assertNotEquals(column1.hashCode(), column3.hashCode()); // різні об'єкти => різні hashCode
    }

    @Test
    void hashCodeShouldBeConsistentWithEqualsForBoxes() {
        assertEquals(box1.hashCode(), box2.hashCode()); // однакові об'єкти => однаковий hashCode
        assertNotEquals(box1.hashCode(), box3.hashCode()); // різні об'єкти => різні hashCode
    }

    @Test
    void toStringShouldContainFieldsForRows() {
        String str = row1.toString();
        assertTrue(str.contains("fields"));
        assertTrue(str.contains("SudokuRow"));
    }

    @Test
    void toStringShouldContainFieldsForColumns() {
        String str = column1.toString();
        assertTrue(str.contains("fields"));
        assertTrue(str.contains("SudokuColumn"));
    }

    @Test
    void toStringShouldContainFieldsForBoxes() {
        String str = box1.toString();
        assertTrue(str.contains("fields"));
        assertTrue(str.contains("SudokuBox"));
    }

    @Test
    void verifyShouldWorkCorrectlyForRows() {
        // Порожні рядки з усіма 0 мають бути невалідні за вашою логікою
        assertFalse(row1.verify()); // ЗМІНИТИ на false

        // Рядок з усіма 1 має бути невалідний (дублікати)
        assertFalse(row3.verify());

        // Створимо валідний рядок
        List<SudokuField> validFields = IntStream.range(1, 10)
                .mapToObj(i -> {
                    SudokuField f = new SudokuField();
                    f.setFieldValue(i);
                    return f;
                })
                .collect(Collectors.toList());
        SudokuRow validRow = new SudokuRow(validFields);
        assertTrue(validRow.verify());
    }

    @Test
    void verifyShouldWorkCorrectlyForColumns() {
        // Порожні колонки з усіма 0 мають бути невалідні
        assertFalse(column1.verify()); // ЗМІНИТИ на false

        // Колонка з усіма 1 має бути невалідний (дублікати)
        assertFalse(column3.verify());
    }

    @Test
    void verifyShouldWorkCorrectlyForBoxes() {
        // Порожні бокси з усіма 0 мають бути невалідні
        assertFalse(box1.verify()); // ЗМІНИТИ на false

        // Бокс з усіма 1 має бути невалідний (дублікати)
        assertFalse(box3.verify());
    }
}