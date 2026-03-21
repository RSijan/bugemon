package ulb.models.tower;

import ulb.models.AttackReward;
import ulb.models.GameObjectReward;
import ulb.models.Reward;
import ulb.models.StatReward;

import java.util.ArrayList;
import java.util.List;

public class CompensationRoom extends Room {
    final List<Reward> rewards = new ArrayList<>();

    @Override
    public void doRoomActivity() {
        rewards.add(StatReward.getRandom());
        rewards.add(GameObjectReward.getRandom());
        rewards.add(AttackReward.getRandom());
    }

    public List<Reward> getRewards() {
        return rewards;
    }
}
