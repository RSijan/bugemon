package ulb;

import ulb.config.Config;
import ulb.models.GameObject;
import ulb.models.Inventory;
import ulb.models.team.Team;
import ulb.models.parsers.GameObjectParser;

public class PlayerState {
    static PlayerState instance;

    Inventory inventory;
    private Team playerTeam;


    public static PlayerState getInstance() {
        if (instance == null) {
            instance = new PlayerState();
        }
        return instance;
    }

    public PlayerState() {
        inventory = new Inventory(GameObjectParser.parseStartingInventory(getClass().getResource(Config.OBJECT_LIST_PATH)));
        playerTeam = new Team("");
    }

    public void resetStartingInventory() {
        inventory = new Inventory(GameObjectParser.parseStartingInventory(getClass().getResource(Config.OBJECT_LIST_PATH)));
    }

    public void resetPlayerTeam() {
        playerTeam = new Team("");
        playerTeam.reset();
        System.out.println("Team reset");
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

    public void setPlayerTeam(Team team) {
        this.playerTeam = team;
    }
}
