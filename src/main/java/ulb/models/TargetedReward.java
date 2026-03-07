package ulb.models;

import ulb.App;
import ulb.PlayerState;
import ulb.controllers.MetaController;

public abstract class TargetedReward extends Reward {
    protected abstract void apply(Bugemon bugemon);

    @Override
    public void applyReward(PlayerState state) {
        App.getMetaController().getBugemonRewardScreenController().setReward(this);
        App.getMetaController().switchScene(MetaController.Scenes.BUGEMON_REWARD_SCREEN);
    }
}
