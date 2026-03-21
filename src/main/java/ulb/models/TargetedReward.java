package ulb.models;

import com.google.inject.Inject;
import ulb.App;
import ulb.PlayerState;
import ulb.controllers.IMetaController;
import ulb.controllers.Scenes;
import ulb.controllers.reward.BugemonRewardScreenController;
import ulb.controllers.MetaController;
import ulb.models.bugemon.Bugemon;

public abstract class TargetedReward extends Reward {
    private final BugemonRewardScreenController bugemonRewardScreenController;
    private final IMetaController metaController;

    @Inject
    public TargetedReward(IMetaController metaController, BugemonRewardScreenController bugemonRewardScreenController) {
        this.metaController = metaController;
        this.bugemonRewardScreenController = bugemonRewardScreenController;
    }

    public abstract void apply(Bugemon bugemon);

    @Override
    public void applyReward(PlayerState state) {
        bugemonRewardScreenController.setReward(this);
        metaController.switchScene(Scenes.BUGEMON_REWARD_SCREEN);
    }
}
