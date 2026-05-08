package ulb.services.network;

import ulb.models.combat.CombatStep;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.network.messages.dto.CombatStepDTO;

import java.util.ArrayList;
import java.util.List;

/**
 * Service responsible for converting {@link CombatStep} objects into {@link CombatStepDTO}
 * for network transmission.
 *
 * This converter extracts identifiers from complex objects to ensure safe JSON serialization
 * and prevent infinite recursion during network transfer.
 */
public class CombatStepDTOConverter {

    /**
     * Converts a single CombatStep into a CombatStepDTO.
     *
     * @param step the combat step to convert
     * @return the corresponding DTO, ready for network transmission
     */
    public CombatStepDTO convertStep(CombatStep step) {
        String attackerId = extractBugemonId(step.getBugemonAttacker());
        String targetId = extractBugemonId(step.getBugemonTarget());
        String attackId = extractAttackId(step.getAttack());

        return new CombatStepDTO(
                step.getStepType(),
                step.getMessage(),
                attackerId,
                targetId,
                attackId
        );
    }

    /**
     * Converts a list of CombatSteps into a list of CombatStepDTOs.
     *
     * @param steps the list of combat steps to convert
     * @return a list of DTOs ready for network transmission
     */
    public List<CombatStepDTO> convertSteps(List<CombatStep> steps) {
        List<CombatStepDTO> dtos = new ArrayList<>();
        for (CombatStep step : steps) {
            dtos.add(convertStep(step));
        }
        return dtos;
    }

    /**
     * Extracts a unique identifier from a Bugemon.
     * Uses the Bugemon's base data ID.
     *
     * @param bugemon the Bugemon to extract the ID from, or null
     * @return the ID string, or null if the Bugemon is null
     */
    private String extractBugemonId(Bugemon bugemon) {
        if (bugemon == null) {
            return null;
        }
        return bugemon.getName();
    }

    /**
     * Extracts a unique identifier from an Attack.
     * Uses the Attack's ID or name as a fallback.
     *
     * @param attack the Attack to extract the ID from, or null
     * @return the ID string, or null if the Attack is null
     */
    private String extractAttackId(Attack attack) {
        if (attack == null) {
            return null;
        }
        return attack.getName();
    }
}
