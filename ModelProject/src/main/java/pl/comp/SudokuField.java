package pl.comp;

import javafx.beans.property.SimpleIntegerProperty;
import org.apache.commons.lang3.builder.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.comp.exceptions.SudokuBoardException;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;

public class SudokuField implements Serializable, Cloneable, Comparable<SudokuField> {
    @Serial
    private static final long serialVersionUID = 1L;

    private transient SimpleIntegerProperty fieldValue;
    private int savedValue;

    private static final Logger logger = LoggerFactory.getLogger(SudokuField.class);

    public SudokuField() {
        this.fieldValue = new SimpleIntegerProperty(0);
    }

    public SudokuField(int value) {
        this.fieldValue = new SimpleIntegerProperty(value);
        this.savedValue = value;
    }

    public int getFieldValue() {
        return fieldValue.get();
    }

    public void setFieldValue(int value) {
        if (value < 0 || value > 9) {
            logger.error("Attempted to set invalid value: {}", value);
            throw new SudokuBoardException(LocaleManager.getMessage("board.invalidFieldValue"));
        }
        this.fieldValue.set(value);
        savedValue = value;
    }

    public SimpleIntegerProperty valueProperty() {
        return fieldValue;
    }

    @Override
    public SudokuField clone() {
        try {
            SudokuField cloned = (SudokuField) super.clone();
            cloned.fieldValue = new SimpleIntegerProperty(this.getFieldValue());
            cloned.savedValue = this.getFieldValue();
            return cloned;
        } catch (CloneNotSupportedException e) {
            logger.error("Cloning failed for SudokuField", e);
            throw new SudokuBoardException(LocaleManager.getMessage("board.cloneError"), e);
        }
    }

    @Serial
    private void writeObject(ObjectOutputStream out) throws IOException {
        savedValue = getFieldValue();
        out.defaultWriteObject();
    }

    @Serial
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        fieldValue = new SimpleIntegerProperty(savedValue);
    }

    @Override
    public int compareTo(SudokuField other) {
        if (other == null) {
            logger.error("Attempted to compare SudokuField to null");
            throw new SudokuBoardException(LocaleManager.getMessage("board.compareToNull"));
        }
        return Integer.compare(this.getFieldValue(), other.getFieldValue());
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
                .append(this.getFieldValue(), other.getFieldValue())
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(this.getFieldValue())
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
                .append("value", getFieldValue())
                .toString();
    }
}
