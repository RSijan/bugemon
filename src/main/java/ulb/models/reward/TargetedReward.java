package ulb.models.reward;

import ulb.models.bugemon.Bugemon;

/**
 * Represents a type of reward that must be applied to a specific target Bugemon.
 * This class extends the basic Reward functionality by adding a target-specific application logic.
 */
public abstract class TargetedReward extends Reward {
    /**
     * Applies the effect of this reward to the specified Bugemon.
     *
     * @param bugemon the target Bugemon that will receive the reward's benefits.
     */
    public abstract void apply(Bugemon bugemon);

    /**
     * Accepts a reward visitor for type-specific behavior (double dispatch).
     *
     * @param visitor visitor handling the concrete reward subtype
     */
    public abstract void accept(TargetedRewardVisitor visitor);
}
