package ulb.models;

public abstract class TargetedReward implements Reward {
    protected abstract void apply(Bugemon bugemon);

    @Override
    public void applyReward() {
        // TODO: Bugemon selection window
        apply(null);
    }
}
