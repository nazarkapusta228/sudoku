package pl.comp;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.exceptions.ValidationException;

import java.io.Serial;
import java.io.Serializable;

public class SudokuField implements Serializable, Cloneable, Comparable<SudokuField> {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final Logger logger = LoggerFactory.getLogger(SudokuField.class);

    private int value;

    public SudokuField() {
        this.value = 0;
        logger.debug("SudokuField created with initial value 0");
    }

    public int getFieldValue() {
        return value;
    }

    public void setFieldValue(int value) {
        if (value < 0 || value > 9) {
            logger.error("Attempted to set invalid value {} in SudokuField", value);
            throw new ValidationException("invalid.sudoku.value", value);
        }
        logger.debug("SudokuField value set to {}", value);
        this.value = value;
    }

    @Override
    public SudokuField clone() {
        try {
            SudokuField cloned = (SudokuField) super.clone();
            logger.debug("SudokuField cloned successfully");
            return cloned;
        } catch (CloneNotSupportedException e) {
            logger.error("Cloning SudokuField failed", e);
            throw new ValidationException("clone.failed", e);
        }
    }

    @Override
    public int compareTo(SudokuField other) {
        if (other == null) {
            logger.error("Attempted to compare SudokuField to null");
            throw new ValidationException("null.argument");
        }
        return Integer.compare(this.value, other.value);
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SudokuField)) {
            return false;
        }
        SudokuField other = (SudokuField) obj;

        return new EqualsBuilder()
                .append(value, other.value)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(value)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
                .append("value", value)
                .toString();
    }
}
