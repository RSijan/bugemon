package ulb.models;

import ulb.App;
import ulb.PlayerState;
import ulb.controllers.MetaController;
import ulb.models.bugemon.Bugemon;

public abstract class TargetedReward extends Reward {
    public abstract void apply(Bugemon bugemon);

    @Override
    public void applyReward(PlayerState state) {
        App.getMetaController().getBugemonRewardScreenController().setReward(this);
        App.getMetaController().switchScene(MetaController.Scenes.BUGEMON_REWARD_SCREEN);
    }
}
