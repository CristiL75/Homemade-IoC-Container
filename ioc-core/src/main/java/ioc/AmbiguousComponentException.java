package ioc;

public class AmbiguousComponentException extends RuntimeException {
    public AmbiguousComponentException(String message) {
        super(message);
    }
}
