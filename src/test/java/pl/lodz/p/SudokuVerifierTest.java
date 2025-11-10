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

        row1 = new SudokuRow(fields1);
        row2 = new SudokuRow(fields2);
        row3 = new SudokuRow(fields3);
    }

    @Test
    void equalsShouldWorkCorrectly() {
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
    void hashCodeShouldBeConsistentWithEquals() {
        assertEquals(row1.hashCode(), row2.hashCode()); // однакові об’єкти => однаковий hashCode
        assertNotEquals(row1.hashCode(), row3.hashCode()); // різні об’єкти => різні hashCode (можливо)
    }

    @Test
    void toStringShouldContainFields() {
        String str = row1.toString();
        assertTrue(str.contains("fields"));
        assertTrue(str.contains("SudokuRow"));
    }

}
