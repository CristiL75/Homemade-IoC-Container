package ioc;

public class ComponentInstantiationException extends RuntimeException {
    public ComponentInstantiationException(String message, Throwable cause) {
        super(message, cause);
    }
}
