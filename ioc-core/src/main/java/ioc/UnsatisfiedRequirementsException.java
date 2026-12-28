package ioc;

public class UnsatisfiedRequirementsException extends RuntimeException {
    public UnsatisfiedRequirementsException(String message) {
        super(message);
    }
}
