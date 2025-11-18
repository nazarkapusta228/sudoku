package pl.lodz.p;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;



public abstract class SudokuVerifier implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    protected final List<SudokuField> fields;

    SudokuVerifier(List<SudokuField> fields) {
        this.fields = fields;
    }

    public boolean verify() {
        List<Integer> numbers = new ArrayList<>();

        for (SudokuField field : fields) {
            int value = field.getFieldValue();

            if (numbers.contains(value)) {
                return false;
            }

            numbers.add(value);
        }
        return true;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SudokuVerifier)) {
            return false;
        }
        SudokuVerifier other = (SudokuVerifier) obj;
        return new EqualsBuilder()
                .append(fields, other.fields)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(fields)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
                .append("fields", fields)
                .toString();
    }
}
