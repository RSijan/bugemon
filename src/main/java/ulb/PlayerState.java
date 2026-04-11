package ulb;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.config.Config;
import ulb.models.Inventory;
import ulb.models.bugemon.Bugemon;
import ulb.models.floorgenerator.FloorGrid;
import ulb.models.skilltree.NodeType;
import ulb.models.skilltree.SkillTree;
import ulb.models.team.Team;
import ulb.services.GameObjectService;
import ulb.services.SkillTreeService;
import ulb.utils.Coordinates;
import ulb.utils.Log;

import java.util.List;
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
    private final static Log LOG = new Log(PlayerState.class);
    private final GameObjectService gameObjectService;
    private Coordinates position;
    private Inventory inventory;
    private Team playerTeam;
    private final SkillTree skillTree;

    @Inject
    public PlayerState(GameObjectService gameObjectService, SkillTreeService skillTreeService) {
        this.gameObjectService = gameObjectService;
        inventory = new Inventory(gameObjectService.getStartingInventory(getClass().getResource(Config.OBJECT_LIST_PATH)));
        playerTeam = new Team("");
        position = new Coordinates(FloorGrid.START_ROOM_X, FloorGrid.START_ROOM_Y);

        this.skillTree = new SkillTree(skillTreeService.getAllNodes());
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
        LOG.log("Player moved to : (" + dx + ", " + dy + ")");
        move(new Coordinates(dx, dy));
    }

    /**
     * Moves the player a relative amount
     *
     * @param delta motion vector
     */
    public void move(Coordinates delta) {
        LOG.log("Player moved to : (" + delta.x + ", " + delta.y + ")");
        position = position.add(delta);
    }

    public void resetStartingInventory() {
        inventory = new Inventory(gameObjectService.getStartingInventory(getClass().getResource(Config.OBJECT_LIST_PATH)));
    }

    public Stream<Bugemon> streamBugemon(){
        return this.playerTeam.stream();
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

    public SkillTree getSkillTree() {
        return skillTree;
    }

    public List<Bugemon> getPlayerTeamMembers(){
        return this.playerTeam.getMembers();
    }

    public int getSkillTreeMinX(){
        return this.skillTree.getMinX();
    }

    public int getSkillTreeMinY(){
        return this.skillTree.getMinY();
    }

    public int getSkillTreeWidth(){
        return this.skillTree.getTreeWidth();
    }

    public int getSkillTreeHeight(){
        return this.skillTree.getTreeHeight();
    }

    public String getSkillTreeNodeName(Coordinates coordinates){
        return this.skillTree.getNodeName(coordinates);
    }

    public String getSkillTreeNodeDescription(Coordinates coordinates){
        return this.skillTree.getNodeDescription(coordinates);
    }

    public NodeType getSkillTreeNodeType(Coordinates coordinates) {
        return this.skillTree.getNodeType(coordinates);
    }

    public Stream<Coordinates> getSkillTreeNodeParentCoordinates(Coordinates coordinates) {
        return this.skillTree.getNodeParentCoordinates(coordinates);
    }

    public boolean hasSkillTreeNode(Coordinates coordinates) {
        return this.skillTree.hasNodeAt(coordinates);
    }
}
