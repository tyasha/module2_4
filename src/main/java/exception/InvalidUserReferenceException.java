package exception;

public class InvalidUserReferenceException extends RuntimeException {
    public InvalidUserReferenceException(String message) {
        super(message);
    }
}
