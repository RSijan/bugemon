package ulb.models.tower;

import com.google.inject.Inject;
import ulb.App;
import ulb.controllers.IMetaController;
import ulb.controllers.MetaController;
import ulb.controllers.reward.BugemonRewardScreenController;
import ulb.controllers.reward.FloorRewardScreenController;
import ulb.models.AttackReward;
import ulb.models.GameObjectReward;
import ulb.models.Reward;
import ulb.models.StatReward;

import java.util.ArrayList;
import java.util.List;

public class CompensationRoom extends Room {
    final IMetaController metaController;
    final BugemonRewardScreenController bugemonRewardScreenController;
    final FloorRewardScreenController floorRewardScreenController;

    @Inject
    public CompensationRoom(IMetaController metaController, BugemonRewardScreenController bugemonRewardScreenController, FloorRewardScreenController floorRewardScreenController) {
        this.metaController = metaController;
        this.bugemonRewardScreenController = bugemonRewardScreenController;
        this.floorRewardScreenController = floorRewardScreenController;
    }

    @Override
    public void doRoomActivity() {
        List<Reward> rewards = new ArrayList<>();

        rewards.add(StatReward.getRandom(metaController, bugemonRewardScreenController));
        rewards.add(GameObjectReward.getRandom(metaController));
        rewards.add(AttackReward.getRandom(metaController, bugemonRewardScreenController));

        floorRewardScreenController.setRewards(rewards);
    }

}
