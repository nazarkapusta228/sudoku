package pl.comp.exceptions;

public class DataAccessException extends AppException {

    public DataAccessException(String key, Object... args) {
        super(key, args);
    }

    public DataAccessException(String key, Throwable cause, Object... args) {
        super(key, cause, args);
    }
}
