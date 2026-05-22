package ulb.models.combat.actions;

/**
 * Represents an action that can be executed during a combat turn (attack, item, flee, etc.).
 */
public interface CombatAction {

    /**
     * Executes the combat action and applies its effects to the combat state.
     */
    void process();
}