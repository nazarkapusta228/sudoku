package pl.comp.exceptions;

public class SudokuException extends RuntimeException {

    private final String key;

    public SudokuException(String key) {
        super(getMessageFromKey(key));
        this.key = key;
    }

    public SudokuException(String key, Throwable cause) {
        super(getMessageFromKey(key), cause);
        this.key = key;
    }

    public SudokuException(String key, Throwable cause, java.util.Locale locale) {
        super(getMessageFromKey(key, locale), cause);
        this.key = key;
    }

    public SudokuException(String key, java.util.Locale locale) {
        super(getMessageFromKey(key, locale));
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public String getMessageKey() {
        return key;
    }

    private static String getMessageFromKey(String key) {
        return getMessageFromKey(key, null);
    }

    private static String getMessageFromKey(String key, java.util.Locale locale) {
        // Використовуємо LocaleManager
        return locale == null ? pl.comp.LocaleManager.getMessage(key)
                : pl.comp.LocaleManager.getMessage(key, locale);
    }
}
