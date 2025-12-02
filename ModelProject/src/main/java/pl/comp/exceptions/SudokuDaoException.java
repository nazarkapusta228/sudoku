package pl.comp.exceptions;

import java.util.Locale;

public class SudokuDaoException extends SudokuException {

    public SudokuDaoException(String key) {
        super(key);
    }

    public SudokuDaoException(String key, Throwable cause) {
        super(key, cause);
    }

    public SudokuDaoException(String key, Locale locale) {
        super(key, null, locale);
    }

    public SudokuDaoException(String key, Throwable cause, Locale locale) {
        super(key, cause, locale);
    }
}
