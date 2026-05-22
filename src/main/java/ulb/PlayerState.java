package ulb;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.config.Config;
import ulb.models.bugemon.Bugemon;
import ulb.models.floorgenerator.FloorGenerator;
import ulb.models.gameobject.GameObject;
import ulb.models.gameobject.Inventory;
import ulb.models.skilltree.SkillTree;
import ulb.models.team.Team;
import ulb.services.GameObjectService;
import ulb.services.skilltree.SkillTreeService;
import ulb.utils.Coordinates;
import ulb.utils.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Singleton class that maintains the current state of the player.
 * <p>
 * This class tracks the player's world coordinates, their inventory,
 * and their Bugemon team across different screens and floors.
 * </p>
 */
@Singleton
public class PlayerState {
    private static final Log LOG = new Log(PlayerState.class);
    private final GameObjectService gameObjectService;
    private Coordinates position;
    private Inventory inventory;
    private Team playerTeam;
    private final SkillTree skillTree;
    private int skillPoints;
    private List<GameObject> bonusItemsChoices = new ArrayList<>();
    private final String playerId;
    private String displayName;

    @Inject
    public PlayerState(GameObjectService gameObjectService, SkillTreeService skillTreeService) {
        this.gameObjectService = gameObjectService;
        inventory  = new Inventory(gameObjectService.getStartingInventory(getClass().getResource(Config.OBJECT_LIST_PATH)));
        playerTeam = new Team("");
        position   = new Coordinates(FloorGenerator.START_ROOM_X, FloorGenerator.START_ROOM_Y);

        this.skillTree = skillTreeService.buildInitialSkillTree();
        this.skillPoints = 0;
        this.playerId = UUID.randomUUID().toString();
        this.displayName = "";
    }

    public void resetPosition() {
        position = new Coordinates(FloorGenerator.START_ROOM_X, FloorGenerator.START_ROOM_Y);
    }

    /**
     * Moves the player a relative amount
     *
     * @param dx how many tiles the player should move to the right
     * @param dy how many tiles the player should move down
     */
    public void move(int dx, int dy) {
        LOG.log("Player moved to : (" + dx + ", " + dy + ")");
        move(new Coordinates(dx, dy));
    }

    /**
     * Moves the player a relative amount
     *
     * @param delta motion vector
     */
    public void move(Coordinates delta) {
        LOG.log("Player moved to : (" + delta.getX() + ", " + delta.getY() + ")");
        position = position.add(delta);
    }

    public void resetStartingInventory() {
        inventory = new Inventory(gameObjectService.getStartingInventory(getClass().getResource(Config.OBJECT_LIST_PATH)));
        for (GameObject item : bonusItemsChoices) {
            this.inventory.addGameObject(item);
        }
    }

    public void earnSKillPoint() {
        this.skillPoints++;
    }

    public Stream<Bugemon> streamBugemon(){
        return this.playerTeam.stream();
    }

    public int getX() {
        return position.getX();
    }

    public int getY() {
        return position.getY();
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

    public void setDisplayName(String displayName){ this.displayName = displayName;}

    public Inventory getInventory() {
        return inventory;
    }

    public String getPlayerId() {
        return playerId;
    }

    public String getDisplayName(){ return displayName;}

    /**
     * Adds a game object to the player's inventory.
     *
     * @param object game object to add
     */
    public void addGameObjectToInventory(GameObject object) {
        this.inventory.addGameObject(object);
    }

    public int getPlayerTeamSize() {
        return playerTeam.getCurrentSize();
    }

    public SkillTree getSkillTree() {
        return skillTree;
    }

    public int getSkillPoints() { return skillPoints; }

    public void setBonusItemsChoices(List<GameObject> choices) {
        this.bonusItemsChoices = choices;
    }

    public List<Bugemon> getPlayerTeamMembers(){
        return this.playerTeam.getMembers();
    }
}
