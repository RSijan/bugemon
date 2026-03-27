package ulb.controllers.tower;

import ulb.controllers.Controller;
import ulb.controllers.MetaController;
import ulb.PlayerState;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;
import ulb.models.tower.*;
import ulb.views.tower.FloorTextScreenView;

import java.util.List;


public class FloorController extends Controller<FloorTextScreenView> {

    private Floor floor;
    private final PlayerState playerState;

    public FloorController(MetaController metaController, PlayerState gameState) throws Exception {
        super(metaController, new FloorTextScreenView());
        this.view.setController(this);
        this.floor = new Floor();
        this.view.setNextFloorText();
        this.playerState = gameState;
    }

    public void skipFloorScreen() throws Exception {
        this.metaController.switchScene(MetaController.Scenes.FLOOR_TEXT_SCREEN);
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
            this.metaController.switchScene(MetaController.Scenes.CONTROLLED_COMBAT_SCREEN);
        } else if (currentRoom instanceof CompensationRoom) {
            currentRoom.doRoomActivity();
            metaController.switchScene(MetaController.Scenes.FLOOR_REWARD_SCREEN);
        } else {
            processNextRoom();
        }
    }

    public void compensationTaked() throws Exception {
        processNextRoom();
    }
    public Room getRoom(){
        Room currentRoom = this.floor.getRoom();
        return currentRoom;
    }

    public int getFloorNumber(){
        return this.floor.getFloorNumber();
    }


    public void processXPAttributions(){
        int floorNumber = this.floor.getFloorNumber();
        List<Bugemon> playerTeamMembers = playerState.getPlayerTeam().getMembers();
        int enemyTeamSize = playerTeamMembers.size();
        boolean isBossFight = this.floor.getRoom() instanceof BossRoom;
        Team activeTeam = playerState.getPlayerTeam();
        for (Bugemon b : playerTeamMembers) {
            if (b.hasParticipated() == true){
                b.earnXp(floorNumber, enemyTeamSize, isBossFight, activeTeam.getParticipatedNumber());
            }
        }
    }

    public void onCombatFinished() throws Exception {
        boolean playerWon = this.metaController.playerWonLastCombat();
        metaController.resetCombatEngine();

        if (!playerWon) {
            resetFloor();
            return;
        }
        processXPAttributions();
        processNextRoom();
    }

    private void resetFloor() {
        this.playerState.resetStartingInventory();
        this.playerState.resetPlayerTeam();
        this.metaController.resetTeam();
        this.floor = new Floor();
        this.view.setNextFloorText();
        this.metaController.switchScene(MetaController.Scenes.TITLE_SCREEN);
    }


    private void onFloorCompleted() {
        System.out.println("Floor completed " + this.floor.getFloorNumber());

        if (this.floor.isTowerCompleted()) {
            System.out.println("Tower completed " + this.floor.getFloorNumber());
            resetFloor();
        } else {
            this.floor.goToNextFloor();
            this.view.setNextFloorText();
            this.metaController.switchScene(MetaController.Scenes.FLOOR_TEXT_SCREEN);
        }
    }


    public String getFloorName(){
        return this.floor.getFloorName();
    }

}
