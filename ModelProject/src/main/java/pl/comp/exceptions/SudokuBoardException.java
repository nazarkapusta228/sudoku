package pl.comp.exceptions;

import java.util.Locale;

public class SudokuBoardException extends SudokuException {

    public SudokuBoardException(String key) {
        super(key);
    }

    public SudokuBoardException(String key, Throwable cause) {
        super(key, cause);
    }

    public SudokuBoardException(String key, Locale locale) {
        super(key, locale);
    }

    public SudokuBoardException(String key, Throwable cause, Locale locale) {
        super(key, cause, locale);
    }
}
