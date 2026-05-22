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
    private final String targetId;
    /**
     * Constructs a CombatStepDTO.
     *
     * @param stepType   the type of the combat event
     * @param message    the log message to be displayed to the players
     * @param targetId   the unique identifier of the target Bugemon (or null)
     */
    public CombatStepDTO(StepType stepType, String message, String targetId) {
        if (stepType == null) {
            throw new IllegalArgumentException("Step type cannot be null");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message cannot be null or blank");
        }
        this.stepType = stepType;
        this.message = message;
        this.targetId = targetId;
    }

    public StepType getStepType() {
        return stepType;
    }

    public String getMessage() {
        return message;
    }

    public String getTargetId() {
        return targetId;
    }

}