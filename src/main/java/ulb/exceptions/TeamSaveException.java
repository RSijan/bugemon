package ulb.exceptions;

/**
 * This exception indicates that something went wrong while trying to save the player's teams.
 */
public class TeamSaveException extends RuntimeException {
    private final Exception reason;

    public TeamSaveException(Exception reason) {
        this.reason = reason;
    }

    public Exception getReason() {
        return reason;
    }

    @Override
    public String getMessage() {
        return "Failed to save teams due to: " + reason.getMessage();
    }
}
