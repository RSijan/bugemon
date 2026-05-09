package ulb.network.messages.dto;

import ulb.models.combat.StepType;

/**
 * Data Transfer Object for a combat step.
 * Uses simple identifiers instead of complex objects to ensure safe JSON serialization
 * and prevent infinite recursion during network transmission.
 */
public class CombatStepDTO {

    private final StepType stepType;
    private final String message;
    private final String attackerId;
    private final String targetId;
    private final String attackId; // Can be the attack's name or a unique ID

    /**
     * Constructs a CombatStepDTO.
     *
     * @param stepType   the type of the combat event
     * @param message    the log message to be displayed to the players
     * @param attackerId the unique identifier of the attacking Bugemon (or null)
     * @param targetId   the unique identifier of the target Bugemon (or null)
     * @param attackId   the unique identifier or name of the used attack (or null)
     */
    public CombatStepDTO(StepType stepType, String message, String attackerId, String targetId, String attackId) {
        if (stepType == null) {
            throw new IllegalArgumentException("Step type cannot be null");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message cannot be null or blank");
        }
        this.stepType = stepType;
        this.message = message;
        this.attackerId = attackerId;
        this.targetId = targetId;
        this.attackId = attackId;
    }

    public StepType getStepType() {
        return stepType;
    }

    public String getMessage() {
        return message;
    }

    public String getAttackerId() {
        return attackerId;
    }

    public String getTargetId() {
        return targetId;
    }

    public String getAttackId() {
        return attackId;
    }
}