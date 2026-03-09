package ulb.models.tower;

import ulb.App;
import ulb.models.AttackReward;
import ulb.models.GameObjectReward;
import ulb.models.Reward;
import ulb.models.StatReward;

import java.util.ArrayList;
import java.util.List;

public class CompensationRoom extends Room{

    @Override
    public void doRoomActivity() {
        List<Reward> rewards = new ArrayList<>();

        rewards.add(StatReward.getRandom());
        rewards.add(GameObjectReward.getRandom());
        rewards.add(AttackReward.getRandom());

        App.getMetaController().getFloorRewardScreenController().setRewards(rewards);
    }

}
