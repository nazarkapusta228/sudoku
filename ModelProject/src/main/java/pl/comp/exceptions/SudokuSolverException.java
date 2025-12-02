package pl.comp.exceptions;

import java.util.Locale;

public class SudokuSolverException extends SudokuException {

    public SudokuSolverException(String key) {
        super(key);
    }

    public SudokuSolverException(String key, Throwable cause) {
        super(key, cause);
    }

    public SudokuSolverException(String key, Locale locale) {
        super(key, null, locale);
    }

    public SudokuSolverException(String key, Throwable cause, Locale locale) {
        super(key, cause, locale);
    }
}
