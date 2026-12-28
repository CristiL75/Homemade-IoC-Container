package bms;

/** A simulated transport failure that permits retry on the backup gateway. */
public class CommunicationException extends RuntimeException {
    public CommunicationException(String message) {
        super(message);
    }
}
