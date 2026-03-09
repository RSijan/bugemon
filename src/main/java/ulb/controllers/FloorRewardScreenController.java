package ulb.controllers;

import ulb.models.Reward;
import ulb.views.FloorRewardSelectionScreenView;

import java.io.IOException;
import java.util.List;

public class FloorRewardScreenController extends Controller<FloorRewardSelectionScreenView> {

    public void setRewards(List<Reward> rewards) {
        this.rewards = rewards;
        view.setRewards(rewards);
    }

    List<Reward> rewards;

    public FloorRewardScreenController(MetaController metaController) throws IOException {
        super(metaController, new FloorRewardSelectionScreenView());
        this.view.setController(this);
    }

    public void chooseReward(int reward) throws Exception {
        rewards.get(reward).applyReward();
    }
}
