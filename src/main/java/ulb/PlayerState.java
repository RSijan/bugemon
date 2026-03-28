package ulb;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.config.Config;
import ulb.models.Inventory;
import ulb.models.floorgenerator.Coordinates;
import ulb.models.floorgenerator.FloorGrid;
import ulb.models.team.Team;
import ulb.models.parsers.GameObjectParser;

@Singleton
public class PlayerState {
    private Coordinates position;
    private Inventory inventory;
    private Team playerTeam;

    @Inject
    public PlayerState() {
        inventory = new Inventory(GameObjectParser.parseStartingInventory(getClass().getResource(Config.OBJECT_LIST_PATH)));
        playerTeam = new Team("");
        position = new Coordinates(FloorGrid.START_ROOM_X, FloorGrid.START_ROOM_Y);
    }

    public void resetPosition() {
        position = new Coordinates(FloorGrid.START_ROOM_X, FloorGrid.START_ROOM_Y);
    }

    public int getX() {
        return position.x;
    }

    public int getY() {
        return position.y;
    }

    public Coordinates getPosition() {
        return position;
    }

    public void move(int dx, int dy) {
        System.out.println("Player moved to : (" + dx + ", " + dy + ")");
        move(new Coordinates(dx, dy));
    }

    public void move(Coordinates delta) {
        System.out.println("Player moved to : (" + delta.x + ", " + delta.y + ")");
        position = position.add(delta);
    }

    public Team getPlayerTeam() {
        return playerTeam;
    }

    public int getPlayerTeamSize() {
        return playerTeam.getCurrentSize();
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

    public Coordinates getPosition(){return position;}
}
