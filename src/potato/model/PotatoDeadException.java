package potato.model;

/**
 * Our own exception (a CUSTOM EXCEPTION).
 * It is thrown when the player tries to care for a potato that has died.
 */
public class PotatoDeadException extends RuntimeException {

    public PotatoDeadException(String message) {
        super(message);
    }
}
