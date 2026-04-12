package ulb.models.combat;

import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;

/**
 * Represents one loggable step/event in combat resolution.
 */
public class CombatStep {

    private final StepType stepType;
    private final String message;
    private final Bugemon bugemonAttacker;
    private final Bugemon bugemonTarget;
    private final Attack attack;

    /**
     * Creates a combat step with optional actor, target, and attack context.
     *
     * @param stepType        type of combat event
     * @param message         text shown to the player
     * @param bugemonAttacker attacking Bugemon, if any
     * @param bugemonTarget   target Bugemon, if any
     * @param attack          attack used for this step, if any
     */
    public CombatStep(StepType stepType, String message, Bugemon bugemonAttacker, Bugemon bugemonTarget, Attack attack) {
        this.stepType = stepType;
        this.message = message;
        this.bugemonAttacker = bugemonAttacker;
        this.bugemonTarget = bugemonTarget;
        this.attack = attack;
    }

    /**
     * Returns the type of this combat step.
     *
     * @return step type
     */
    public StepType getStepType() {
        return stepType;
    }

    /**
     * Returns the message associated with this step.
     *
     * @return combat log message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns the attacking Bugemon for this step.
     *
     * @return attacker, or {@code null} if not applicable
     */
    public Bugemon getBugemonAttacker() {
        return bugemonAttacker;
    }

    /**
     * Returns the target Bugemon for this step.
     *
     * @return target, or {@code null} if not applicable
     */
    public Bugemon getBugemonTarget() {
        return bugemonTarget;
    }

    /**
     * Returns the attack tied to this step.
     *
     * @return attack, or {@code null} if not applicable
     */
    public Attack getAttack() {
        return attack;
    }
}
