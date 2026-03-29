package ulb.models;

import ulb.models.bugemon.Bugemon;

public abstract class TargetedReward extends Reward {
    public abstract void apply(Bugemon bugemon);
}
