package ulb.controllers.reward;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.controllers.MetaController;
import ulb.models.Reward;
import ulb.views.reward.FloorRewardSelectionScreenView;

import java.io.IOException;
import java.util.List;

@Singleton
public class FloorRewardScreenController extends Controller<FloorRewardSelectionScreenView> {
    final PlayerState playerState;

    public void setRewards(List<Reward> rewards) {
        this.rewards = rewards;
        view.setRewards(rewards);
    }

    List<Reward> rewards;

    @Inject
    public FloorRewardScreenController(IMetaController metaController, PlayerState playerState) throws IOException {
        super(metaController, new FloorRewardSelectionScreenView());
        this.playerState = playerState;
        this.view.setController(this);
    }

    public void chooseReward(int reward) throws Exception {
        rewards.get(reward).applyReward(playerState);
    }
}
