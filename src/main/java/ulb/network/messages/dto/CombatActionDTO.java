package ulb.network.messages.dto;

/**
 * Data Transfer Object representing a player's chosen action for the current turn.
 * Covers all three possible action types: attacking, switching the active Bugemon, or using an item.
 * Field semantics vary by {@link ActionType}.
 */
public class CombatActionDTO {

    public enum ActionType { ATTACK, SWITCH, USE_ITEM }

    private final ActionType actionType;
    private final String sourceId;
    private final String targetId;
    private final String specificActionId;
    private final String opponentId;

    /**
     * @param actionType       the type of action being performed
     * @param sourceId         the ID of the acting Bugemon
     * @param targetId         the ID of the target Bugemon, or null for SWITCH
     * @param specificActionId the ID of the attack or item, or null for SWITCH
     * @param opponentId       the ID of the opponent player to route the message to
     */
    public CombatActionDTO(ActionType actionType, String sourceId, String targetId, String specificActionId, String opponentId) {
        if (actionType == null) {
            throw new IllegalArgumentException("Action type cannot be null");
        }
        if (sourceId == null || sourceId.isBlank()) {
            throw new IllegalArgumentException("Source ID cannot be null or blank");
        }
        if (opponentId == null || opponentId.isBlank()) {
            throw new IllegalArgumentException("Opponent ID cannot be null or blank");
        }
        this.actionType = actionType;
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.specificActionId = specificActionId;
        this.opponentId = opponentId;
    }

    public ActionType getActionType()     { return actionType; }
    public String getSourceId()           { return sourceId; }
    public String getTargetId()           { return targetId; }
    public String getSpecificActionId()   { return specificActionId; }
    public String getOpponentId()         { return opponentId; }
}