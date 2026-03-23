package ulb.controllers.tower;


import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.config.Config;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.controllers.Scenes;
import ulb.controllers.reward.FloorRewardScreenController;
import ulb.models.tower.CombatRoom;
import ulb.models.tower.CompensationRoom;
import ulb.models.tower.Floor;
import ulb.models.tower.Room;
import ulb.views.tower.FloorTextScreenView;


/**
 * Controller responsible for managing the progression of a floor in the tower.
 *
 * <p>This controller handles:
 * <ul>
 *     <li>Transition between rooms</li>
 *     <li>Starting combats</li>
 *     <li>Handling rewards</li>
 *     <li>Managing floor completion and tower progression</li>
 * </ul>
 *
 * <p>It interacts with the {@link Floor} model and updates the associated view
 * {@link FloorTextScreenView} accordingly.
 */
@Singleton
public class FloorController extends Controller<FloorTextScreenView> {

    private Floor floor;
    private final PlayerState playerState;
    private final FloorRewardScreenController floorRewardScreenController;


    /**
     * Creates a FloorController and initializes the first floor.
     *
     * @param metaController central controller managing scene transitions and game flow
     * @param gameState current player state
     * @param floorRewardScreenController controller handling reward display
     * @throws Exception if the view cannot be initialized
     */
    @Inject
    public FloorController(IMetaController metaController, PlayerState gameState, FloorRewardScreenController floorRewardScreenController) throws Exception {
        super(metaController, new FloorTextScreenView());
        this.floorRewardScreenController = floorRewardScreenController;
        this.view.setController(this);
        this.floor = new Floor();
        this.view.setNextFloorText();
        this.playerState = gameState;
    }

    /**
     * Skips the floor introduction screen and starts processing the first room.
     *
     * @throws Exception if a scene transition or room processing fails
     */
    public void skipFloorScreen() throws Exception {
        this.metaController.switchScene(Scenes.FLOOR_TEXT_SCREEN);
        processNextRoom();
    }

    /**
     * Processes the next room in the current floor.
     *
     * <p>Depending on the type of room:
     * <ul>
     *     <li>CombatRoom → starts a combat</li>
     *     <li>CompensationRoom → displays rewards</li>
     *     <li>Other → skips to next room</li>
     * </ul>
     *
     * <p>If the floor is completed, triggers floor completion logic.
     *
     * @throws Exception if room activity or scene transitions fail
     */
    private void processNextRoom() throws Exception {
        this.floor.goToNextRoom();

        if (this.floor.isCompleted()) {
            onFloorCompleted();
            return;
        }

        Room currentRoom = this.floor.getRoom();

        if (currentRoom instanceof CombatRoom) {
            currentRoom.setBugemonNumber(playerState.getPlayerTeam().getCurrentSize());
            currentRoom.doRoomActivity();
            metaController.startCombat(playerState.getPlayerTeam(), currentRoom.getEnemyTeam());
            if (Config.COMBAT_IS_AUTO) {
                this.metaController.switchScene(Scenes.AUTO_COMBAT_SCREEN);
            } else {
                this.metaController.switchScene(Scenes.CONTROLLED_COMBAT_SCREEN);
            }
        } else if (currentRoom instanceof CompensationRoom compensationRoom) {
            compensationRoom.doRoomActivity();
            floorRewardScreenController.setRewards(compensationRoom.getRewards());
            metaController.switchScene(Scenes.FLOOR_REWARD_SCREEN);
        } else {
            processNextRoom();
        }
    }

    /**
     * Called when the player has collected the rewards from a compensation room.
     *
     * <p>Continues the progression by moving to the next room.
     *
     * @throws Exception if processing the next room fails
     */
    public void compensationTaked() throws Exception {
        processNextRoom();
    }

    /**
     * Handles the end of a combat.
     *
     * <p>If the player lost, the floor is reset.
     * Otherwise, continues to the next room.
     *
     * @throws Exception if processing the next step fails
     */
    public void onCombatFinished() throws Exception {
        boolean playerWon = this.metaController.playerWonLastCombat();
        metaController.resetCombatEngine();

        if (!playerWon) {
            resetFloor();
            return;
        }
        processNextRoom();
    }

    /**
     * Resets the current floor and returns the player to the title screen.
     *
     * <p>This includes:
     * <ul>
     *     <li>Resetting player inventory</li>
     *     <li>Reinitializing the floor</li>
     *     <li>Updating the view</li>
     * </ul>
     */
    private void resetFloor() {
        this.playerState.resetStartingInventory();
        this.floor = new Floor();
        this.view.setNextFloorText();
        this.metaController.switchScene(Scenes.TITLE_SCREEN);
    }


    /**
     * Handles the completion of a floor.
     *
     * <p>If the tower is completed, resets the game.
     * Otherwise, advances to the next floor.
     */
    private void onFloorCompleted() {
        System.out.println("Floor completed " + this.floor.getFloorNumber());

        if (this.floor.isTowerCompleted()) {
            System.out.println("Tower completed " + this.floor.getFloorNumber());
            resetFloor();
        } else {
            this.floor.goToNextFloor();
            this.view.setNextFloorText();
            this.metaController.switchScene(Scenes.FLOOR_TEXT_SCREEN);
        }
    }

    /**
     * Returns the display name of the current floor.
     *
     * @return the floor name as a string
     */
    public String getFloorName(){
        return this.floor.getFloorName();
    }

}
