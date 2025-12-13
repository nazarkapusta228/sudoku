package pl.comp.exceptions;

public class ValidationException extends AppException {

    public ValidationException(String key, Object... args) {
        super(key, args);
    }

    public ValidationException(String key, Throwable cause, Object... args) {
        super(key, cause, args);
    }
}