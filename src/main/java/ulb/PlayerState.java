package ulb;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.config.Config;
import ulb.models.Inventory;
import ulb.models.bugemon.Bugemon;
import ulb.models.floorgenerator.Coordinates;
import ulb.models.floorgenerator.FloorGrid;
import ulb.models.team.Team;
import ulb.services.GameObjectService;
import ulb.utils.Log;

import java.util.List;
import java.util.stream.Stream;

@Singleton
public class PlayerState {

    private final GameObjectService gameObjectService;
    private Coordinates position;
    private Inventory inventory;
    private Team playerTeam;

    @Inject
    public PlayerState(GameObjectService gameObjectService) {
        this.gameObjectService = gameObjectService;
        inventory = new Inventory(gameObjectService.getStartingInventory(getClass().getResource(Config.OBJECT_LIST_PATH)));
        playerTeam = new Team("");
        position = new Coordinates(FloorGrid.START_ROOM_X, FloorGrid.START_ROOM_Y);
    }

    public void resetPosition() {
        position = new Coordinates(FloorGrid.START_ROOM_X, FloorGrid.START_ROOM_Y);
    }

    /**
     * Moves the player a relative amount
     *
     * @param dx how many tiles the player should move to the right
     * @param dy how many tiles the player should move down
     */
    public void move(int dx, int dy) {
        Log.log("Player moved to : (" + dx + ", " + dy + ")");
        move(new Coordinates(dx, dy));
    }

    /**
     * Moves the player a relative amount
     *
     * @param delta motion vector
     */
    public void move(Coordinates delta) {
        Log.log("Player moved to : (" + delta.x + ", " + delta.y + ")");
        position = position.add(delta);
    }


    /**
     * Moves the player to the set coordinates
     *
     * @param target where to move the player
     */
    public void goTo(Coordinates target) {
        position = target;
    }

    public void resetStartingInventory() {
        inventory = new Inventory(gameObjectService.getStartingInventory(getClass().getResource(Config.OBJECT_LIST_PATH)));
    }

    public Stream<Bugemon> streamBugemon(){
        return this.playerTeam.stream();
    }

    public void resetPlayerTeam() {
        playerTeam = new Team("");
        playerTeam.reset();
        Log.log("Team reset");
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

    public Team getPlayerTeam() {
        return playerTeam;
    }

    public void setPlayerTeam(Team team) {
        this.playerTeam = team;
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

    public List<Bugemon> getPlayerTeamMembers(){
        return this.playerTeam.getMembers();
    }
}
