package ulb.models.tower;

import ulb.models.AttackReward;
import ulb.models.GameObjectReward;
import ulb.models.Reward;
import ulb.models.StatReward;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a compensation room that grants rewards to the player.
 *
 * <p>When the room activity is executed, a set of random rewards is generated,
 * including stat upgrades, game objects, and attacks.
 */
public class CompensationRoom extends Room {
    final List<Reward> rewards = new ArrayList<>();

    /**
     * Generates a set of random rewards for this room.
     *
     * <p>This includes:
     * <ul>
     *     <li>A random stat reward</li>
     *     <li>A random game object reward</li>
     *     <li>A random attack reward</li>
     * </ul>
     */
    @Override
    public void doRoomActivity() {
        rewards.add(StatReward.getRandom());
        rewards.add(GameObjectReward.getRandom());
        rewards.add(AttackReward.getRandom());
    }

    /**
     * Returns the list of rewards generated in this room.
     *
     * @return list of rewards available to the player
     */
    public List<Reward> getRewards() {
        return rewards;
    }
}

