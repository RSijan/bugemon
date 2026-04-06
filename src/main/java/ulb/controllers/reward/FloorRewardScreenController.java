package ulb.controllers.reward;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.controllers.Scenes;
import ulb.models.GameObjectReward;
import ulb.models.Reward;
import ulb.models.TargetedReward;
import ulb.views.reward.FloorRewardSelectionScreenView;

import java.io.IOException;
import java.util.List;

@Singleton
public class FloorRewardScreenController extends Controller<FloorRewardSelectionScreenView> implements FloorRewardSelectionScreenView.Listener {
    final PlayerState playerState;
    final BugemonRewardScreenController bugemonRewardScreenController;
    List<Reward> rewards;

    @Inject
    public FloorRewardScreenController(IMetaController metaController, PlayerState playerState, BugemonRewardScreenController bugemonRewardScreenController) throws IOException {
        super(metaController, new FloorRewardSelectionScreenView());
        this.playerState = playerState;
        this.bugemonRewardScreenController = bugemonRewardScreenController;
        this.view.setListener(this);
    }

    public void setRewards(List<Reward> rewards) throws IOException {
        this.rewards = rewards;
        view.setRewards(rewards);
    }

    public void chooseReward(int rewardIndex) {
        var reward = rewards.get(rewardIndex);
        if (reward instanceof GameObjectReward gameObjectReward) {
            playerState.getInventory().addGameObject(gameObjectReward.getObject());
            metaController.nextStep();
        } else if (reward instanceof TargetedReward targetedReward) {
            bugemonRewardScreenController.setReward(targetedReward);
            metaController.switchScene(Scenes.BUGEMON_REWARD_SCREEN);
        } else {
            throw new IllegalStateException("Unknown reward type: " + reward.getClass().getName());
        }
    }
}
