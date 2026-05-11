package ulb.network.messages.lobby;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;

/**
 * Message sent by a client to create and host a new lobby.
 */
public class HostRequestMessage extends NetworkMessage {

    private final String playerID;

    private final String displayName;

    /**
     * Constructs a new HostRequestMessage.
     *
     * @param playerID the unique player identifier
     * @param displayName the player display name
     */
    public HostRequestMessage(
            String playerID,
            String displayName
    ) {

        super(MessageType.HOST_REQUEST);

        if (playerID == null || playerID.isBlank()) {
            throw new IllegalArgumentException(
                    "Player ID cannot be null or blank"
            );
        }

        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException(
                    "Display name cannot be null or blank"
            );
        }

        this.playerID = playerID;

        this.displayName = displayName;
    }

    /**
     * Returns the player unique identifier.
     *
     * @return the player ID
     */
    public String getPlayerID() {

        return playerID;
    }

    /**
     * Returns the player display name.
     *
     * @return the player display name
     */
    public String getDisplayName() {

        return displayName;
    }
}