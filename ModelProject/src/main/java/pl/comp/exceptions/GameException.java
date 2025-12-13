package pl.comp.exceptions;

public class GameException extends AppException {

    public GameException(String key, Object... args) {
        super(key, args);
    }

    public GameException(String key, Throwable cause, Object... args) {
        super(key, cause, args);
    }
}