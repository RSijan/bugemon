package ulb;

import ulb.config.Config;
import ulb.models.GameObject;
import ulb.models.Inventory;
import ulb.models.TargetedReward;
import ulb.models.Team;
import ulb.models.parsers.GameObjectParser;

public class PlayerState {
    static PlayerState instance;

    Inventory inventory;
    Team team;

    public static PlayerState getInstance() {
        if (instance == null) {
            instance = new PlayerState();
        }
        return instance;
    }

    public PlayerState() {
        inventory = new Inventory(GameObjectParser.parseStartingInventory(getClass().getResource(Config.OBJECT_LIST_PATH)));
        team = new Team();
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Team getTeam() {
        return team;
    }
}
