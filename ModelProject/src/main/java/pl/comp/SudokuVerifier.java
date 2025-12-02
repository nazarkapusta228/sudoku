package pl.comp;

import org.apache.commons.lang3.builder.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.exceptions.SudokuException;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public abstract class SudokuVerifier implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    protected List<SudokuField> fields;
    private static final Logger logger = LoggerFactory.getLogger(SudokuVerifier.class);

    SudokuVerifier(List<SudokuField> fields) {
        if (fields == null) {
            logger.error("Attempted to create SudokuVerifier with null fields");
            throw new SudokuException(LocaleManager.getMessage("verifier.nullFields"));
        }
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
