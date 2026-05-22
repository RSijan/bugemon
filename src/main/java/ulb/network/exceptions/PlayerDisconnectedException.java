package ulb.network.exceptions;

/**
 * Thrown when a connected player disconnects unexpectedly during an active
 * game session, either in the lobby or during combat.
 *
 * <p>Callers catching this exception should trigger a rollback of any
 * partial game state and notify the remaining players.</p>
 */
public class PlayerDisconnectedException extends NetworkException {

    /**
     * Constructs a new {@code PlayerDisconnectedException} with the specified message and cause.
     *
     * @param message a description identifying the disconnected player
     * @param cause   the underlying {@link java.io.EOFException} or {@link java.io.IOException}
     */
    public PlayerDisconnectedException(String message, Throwable cause) {
        super(message, cause);
    }
}
