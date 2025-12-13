package pl.comp.exceptions;

import java.util.Locale;

public class AppException extends RuntimeException {

    private final String key;
    private final Object[] args;

    public AppException(String key, Object... args) {
        super(ExceptionMessageProvider.getMessage(key, Locale.getDefault(), args));
        this.key = key;
        this.args = args;
    }

    public AppException(String key, Throwable cause, Object... args) {
        super(ExceptionMessageProvider.getMessage(key, Locale.getDefault(), args), cause);
        this.key = key;
        this.args = args;
    }

    public String getKey() {
        return key;
    }

    public Object[] getArgs() {
        return args;
    }

    public String getLocalizedMessage(Locale locale) {
        return ExceptionMessageProvider.getMessage(key, locale, args);
    }
}
