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

public class SudokuRow extends SudokuVerifier implements Serializable, Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final Logger logger = LoggerFactory.getLogger(SudokuRow.class);

    public SudokuRow(List<SudokuField> fields) {
        super(fields);
        logger.debug("SudokuRow created with {} fields", fields.size());
    }

    @Override
    public SudokuRow clone() {
        try {
            SudokuRow cloned = (SudokuRow) super.clone();

            List<SudokuField> clonedFields = new ArrayList<>();
            for (SudokuField field : this.fields) {
                clonedFields.add(field.clone());
            }
            cloned.fields = clonedFields;
            logger.debug("SudokuRow cloned successfully");
            return cloned;
        } catch (CloneNotSupportedException e) {
            logger.error("Cloning SudokuRow failed", e);
            throw new ValidationException("clone.failed", e);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SudokuRow)) {
            return false;
        }
        SudokuRow other = (SudokuRow) obj;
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