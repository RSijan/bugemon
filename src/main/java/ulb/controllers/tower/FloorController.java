package ulb.controllers.tower;


import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Singleton;
import ulb.config.Config;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.controllers.MetaController;
import ulb.PlayerState;
import ulb.controllers.Scenes;
import ulb.models.tower.*;
import ulb.views.tower.FloorTextScreenView;


@Singleton
public class FloorController extends Controller<FloorTextScreenView> {

    private Floor floor;
    private final PlayerState playerState;
    private final Injector injector;

    @Inject
    public FloorController(IMetaController metaController, PlayerState gameState, Injector injector) throws Exception {
        super(metaController, new FloorTextScreenView());
        this.injector = injector;
        this.view.setController(this);
        this.floor = new Floor(injector);
        this.view.setNextFloorText();
        this.playerState = gameState;
    }

    public void skipFloorScreen() throws Exception {
        this.metaController.switchScene(Scenes.FLOOR_TEXT_SCREEN);
        processNextRoom();
    }

    private void processNextRoom() throws Exception {
        this.floor.goToNextRoom();

        if (this.floor.isCompleted()) {
            onFloorCompleted();
            return;
        }

        Room currentRoom = this.floor.getRoom();

        if (currentRoom instanceof CombatRoom) {
            ((CombatRoom) currentRoom).setBugemonNumber(playerState.getPlayerTeam().getCurrentSize());
            currentRoom.doRoomActivity();
            metaController.startCombat(playerState.getPlayerTeam(), ((CombatRoom) currentRoom).getEnnemyTeam());
            System.out.println("Entering combat room with index " + this.floor.getCurrentRoomIndex());
            if (Config.COMBAT_IS_AUTO) {
                this.metaController.switchScene(Scenes.AUTO_COMBAT_SCREEN);
            } else {
                this.metaController.switchScene(Scenes.CONTROLLED_COMBAT_SCREEN);
            }
        } else if (currentRoom instanceof CompensationRoom) {
            currentRoom.doRoomActivity();
            metaController.switchScene(Scenes.FLOOR_REWARD_SCREEN);
        } else {
            processNextRoom();
        }
    }

    public void compensationTaked() throws Exception {
        processNextRoom();
    }

    public void onCombatFinished() throws Exception {
        boolean playerWon = this.metaController.playerWonLastCombat();
        metaController.resetCombatEngine();

        if (!playerWon) {
            resetFloor();
            return;
        }
        processNextRoom();
    }

    private void resetFloor() {
        this.playerState.resetStartingInventory();
        this.floor = new Floor(injector);
        this.view.setNextFloorText();
        this.metaController.switchScene(Scenes.TITLE_SCREEN);
    }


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


    public String getFloorName(){
        return this.floor.getFloorName();
    }

}
