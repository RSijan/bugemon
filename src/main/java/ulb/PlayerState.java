package ulb;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.config.Config;
import ulb.models.Inventory;
import ulb.models.team.Team;
import ulb.models.parsers.GameObjectParser;

@Singleton
public class PlayerState {
    private Inventory inventory;
    private Team playerTeam;

    @Inject
    public PlayerState() {
        inventory = new Inventory(GameObjectParser.parseStartingInventory(getClass().getResource(Config.OBJECT_LIST_PATH)));
        playerTeam = new Team("");
    }

    public void resetStartingInventory() {
        inventory = new Inventory(GameObjectParser.parseStartingInventory(getClass().getResource(Config.OBJECT_LIST_PATH)));
    }

    public Team getPlayerTeam() {
        return playerTeam;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Team getTeam() {
        return playerTeam;
    }

    public int getPlayerTeamSize() {
        return playerTeam.getCurrentSize();
    }

    public void setPlayerTeam(Team team) {
        this.playerTeam = team;
    }
}
