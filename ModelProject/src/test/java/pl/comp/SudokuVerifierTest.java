package pl.comp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.comp.exceptions.ValidationException;

import java.util.ArrayList;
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

    static class SudokuVerifierConcrete extends SudokuVerifier {
        SudokuVerifierConcrete(List<SudokuField> fields) {
            super(fields);
        }
    }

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

        column1 = new SudokuColumn(fields1);
        column2 = new SudokuColumn(fields2);
        column3 = new SudokuColumn(fields3);

        box1 = new SudokuBox(fields1);
        box2 = new SudokuBox(fields2);
        box3 = new SudokuBox(fields3);
    }

    @Test
    void equalsHashCodeToStringCoverageForVerifier() {
        List<SudokuField> fields = IntStream.range(0, 9)
                .mapToObj(i -> {
                    SudokuField f = new SudokuField();
                    f.setFieldValue(i);
                    return f;
                })
                .collect(Collectors.toList());

        SudokuVerifier verifier1 = new SudokuVerifierConcrete(fields);
        SudokuVerifier verifier2 = new SudokuVerifierConcrete(fields);

        // equals
        assertEquals(verifier1, verifier2);
        assertEquals(verifier1, verifier1);
        assertNotEquals(null, verifier1);
        assertNotEquals("string", verifier1);

        // hashCode
        assertEquals(verifier1.hashCode(), verifier2.hashCode());

        // toString
        String str = verifier1.toString();
        assertTrue(str.contains("fields"));
    }

    @Test
    void equalsShouldWorkCorrectlyForRows() {
        assertEquals(row1, row2);
        assertNotEquals(row3, row1);
        assertEquals(row1, row1);
        assertNotEquals(null, row1);
        assertNotEquals("some string", row1);
    }

    @Test
    void equalsShouldWorkCorrectlyForColumns() {
        assertEquals(column1, column2);
        assertNotEquals(column3, column1);
        assertEquals(column1, column1);
        assertNotEquals(null, column1);
        assertNotEquals("some string", column1);
    }

    @Test
    void equalsShouldWorkCorrectlyForBoxes() {
        assertEquals(box1, box2);
        assertNotEquals(box3, box1);
        assertEquals(box1, box1);
        assertNotEquals(null, box1);
        assertNotEquals("some string", box1);
    }

    @Test
    void differentTypesShouldNotBeEqual() {
        assertNotEquals(row1, column1);
        assertNotEquals(row1, box1);
        assertNotEquals(column1, box1);
        assertNotEquals(new SudokuField(), row1);
    }

    @Test
    void hashCodeShouldBeConsistentWithEqualsForRows() {
        assertEquals(row1.hashCode(), row2.hashCode());
        assertNotEquals(row1.hashCode(), row3.hashCode());
    }

    @Test
    void hashCodeShouldBeConsistentWithEqualsForColumns() {
        assertEquals(column1.hashCode(), column2.hashCode());
        assertNotEquals(column1.hashCode(), column3.hashCode());
    }

    @Test
    void hashCodeShouldBeConsistentWithEqualsForBoxes() {
        assertEquals(box1.hashCode(), box2.hashCode());
        assertNotEquals(box1.hashCode(), box3.hashCode());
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
        assertFalse(row1.verify());
        assertFalse(row3.verify());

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
        assertFalse(column1.verify());
        assertFalse(column3.verify());
    }

    @Test
    void verifyShouldWorkCorrectlyForBoxes() {
        assertFalse(box1.verify());
        assertFalse(box3.verify());
    }

    @Test
    void constructor_shouldThrowValidationException_forNullList() {
        assertThrows(
                ValidationException.class,
                () -> new SudokuVerifierConcrete(null)
        );
    }

    @Test
    void constructor_shouldThrowValidationException_forListContainingNullElement() {
        List<SudokuField> fieldsWithNull = new ArrayList<>();
        fieldsWithNull.add(null);

        assertThrows(ValidationException.class, () -> new SudokuVerifierConcrete(fieldsWithNull));
    }

}
