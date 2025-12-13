package pl.comp;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.exceptions.ValidationException;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class SudokuColumn extends SudokuVerifier implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final Logger logger = LoggerFactory.getLogger(SudokuColumn.class);

    public SudokuColumn(List<SudokuField> fields) {
        super(fields);
        logger.debug("SudokuColumn created with {} fields", fields.size());
    }

    @Override
    public SudokuColumn clone() {
        try {
            SudokuColumn cloned = (SudokuColumn) super.clone();

            List<SudokuField> clonedFields = new ArrayList<>();
            for (SudokuField field : this.fields) {
                clonedFields.add(field.clone());
            }
            cloned.fields = clonedFields;
            logger.debug("SudokuColumn cloned successfully");
            return cloned;
        } catch (CloneNotSupportedException e) {
            logger.error("Cloning SudokuColumn failed", e);
            throw new ValidationException("clone.failed", e);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SudokuColumn)) {
            return false;
        }
        SudokuColumn other = (SudokuColumn) obj;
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

    public List<SudokuField> getFields() {
        return fields;
    }

}