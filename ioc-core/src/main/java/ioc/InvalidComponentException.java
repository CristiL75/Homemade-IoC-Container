package ioc;

public class InvalidComponentException extends RuntimeException {
    public InvalidComponentException(String message) {
        super(message);
    }
}
