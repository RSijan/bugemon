package ulb.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ulb.controllers.combat.ControlledCombatController;
import ulb.controllers.combat.DefeatController;
import ulb.controllers.combat.VictoryController;
import ulb.controllers.reward.BugemonLevelUpRewardScreenController;
import ulb.models.team.Team;
import ulb.controllers.reward.BugemonRewardScreenController;
import ulb.controllers.reward.FloorRewardScreenController;
import ulb.controllers.reward.ReplaceAttackScreenController;
import ulb.controllers.team.TeamManagementController;
import ulb.controllers.tower.TowerFloorController;
import ulb.models.tower.Room;

@Singleton
public class MetaController implements IMetaController {
    private final Stage stage;

    private final TowerFloorController towerFloorController;
    private final TitleScreenController titleScreenController;
    private final AddBugemonScreenController addBugemonScreenController;
    private final BugemonRewardScreenController bugemonRewardScreenController;
    private final ReplaceAttackScreenController replaceAttackScreenController;
    private final FloorRewardScreenController floorRewardScreenController;
    private final BugemonLevelUpRewardScreenController bugemonLevelUpRewardScreenController;
    private final ControlledCombatController controlledCombatController;
    private final TeamManagementController teamManagementController;
    private final VictoryController victoryController;
    private final DefeatController defeatController;


    @Inject
    public MetaController(@Nullable Stage stage, TowerFloorController towerFloorController, TitleScreenController titleScreenController, BugemonRewardScreenController bugemonRewardScreenController, ReplaceAttackScreenController replaceAttackScreenController, FloorRewardScreenController floorRewardScreenController, ControlledCombatController controlledCombatController, TeamManagementController teamManagementController, VictoryController victoryController, DefeatController defeatController, AddBugemonScreenController addBugemonScreenController, BugemonLevelUpRewardScreenController bugemonLevelUpRewardScreenController) {
        this.stage = stage;
        this.towerFloorController = towerFloorController;
        this.titleScreenController = titleScreenController;
        this.addBugemonScreenController = addBugemonScreenController;//todo reprendre ici
        this.bugemonRewardScreenController = bugemonRewardScreenController;
        this.replaceAttackScreenController = replaceAttackScreenController;
        this.floorRewardScreenController = floorRewardScreenController;
        this.controlledCombatController = controlledCombatController;
        this.teamManagementController = teamManagementController;
        this.victoryController = victoryController;
        this.defeatController = defeatController;
        this.bugemonLevelUpRewardScreenController = bugemonLevelUpRewardScreenController;
    }

    @Override
    public final void switchScene(@NonNull Scenes scene) {
        switch (scene) {
            case Scenes.TITLE_SCREEN ->
            this.titleScreenController.show(this.stage);
            case Scenes.TOWER_FLOOR_SCREEN ->
                this.towerFloorController.show(this.stage);
            case Scenes.TEAM_MANAGEMENT_SCREEN ->
                    this.teamManagementController.show(this.stage);
            case ADD_BUGEMON_SCREEN ->
                    this.addBugemonScreenController.show(this.stage);
            case Scenes.CONTROLLED_COMBAT_SCREEN ->
                this.controlledCombatController.show(this.stage);
            case Scenes.BUGEMON_REWARD_SCREEN ->
                    this.bugemonRewardScreenController.show(this.stage);
            case Scenes.FLOOR_REWARD_SCREEN ->
                    this.floorRewardScreenController.show(this.stage);
            case Scenes.REPLACE_ATTACK_SCREEN ->
                    this.replaceAttackScreenController.show(this.stage);
            case Scenes.VICTORY_SCREEN -> {
                    this.victoryController.initVictoryScreen();
                    this.victoryController.show(this.stage);
            }
            case Scenes.DEFEAT_SCREEN ->
                    this.defeatController.show(this.stage);
            case Scenes.BUGEMON_LEVELUP_REWARD ->
                this.bugemonLevelUpRewardScreenController.show(this.stage);
            default ->
                throw new IllegalArgumentException("Invalid scene");
        }
    }


    @Override
    public void selectTeam(){
        this.teamManagementController.reset();
        this.switchScene(Scenes.TEAM_MANAGEMENT_SCREEN);
    }

    @Override
    public void startNewGame() {
        this.switchScene(Scenes.TOWER_FLOOR_SCREEN);
    }

    @Override
    public void addBugemon() {
        this.switchScene(Scenes.ADD_BUGEMON_SCREEN);
    }

    @Override
    public void quitAddBugemon() {
        this.switchScene(Scenes.TITLE_SCREEN);
    }

    @Override
    public void quit() {
        Platform.exit();
        System.exit(0);
    }

    @Override
    public void nextStep() throws Exception {
        System.out.println("on arrive ici 4");
        towerFloorController.roomCompleted();
        this.switchScene(Scenes.TOWER_FLOOR_SCREEN);
    }

    @Override
    public void onCombatFinished(boolean playerWon) throws Exception {
        System.out.println("on arrive ici 2");
        towerFloorController.onCombatFinished(playerWon);
    }

    @Override
    public void startCombat(Team playerTeam, Team enemyTeam) throws Exception {
        controlledCombatController.startCombat(playerTeam, enemyTeam);
    }

    @Override
    public void resetCombatEngine() {
        this.controlledCombatController.resetCombatEngine();
    }

    @Override
    public boolean playerWonLastCombat() {
        return this.controlledCombatController.hasPlayerWon();
    }

    @Override
    public void playerWonGame(){
        this.switchScene(Scenes.VICTORY_SCREEN);
    }

    @Override
    public void handleBugemonLevelUpRewards(){
        this.switchScene(Scenes.BUGEMON_LEVELUP_REWARD);
    }

    @Override
    public void playerLostGame(){
        this.switchScene(Scenes.DEFEAT_SCREEN);
    }

    public ReplaceAttackScreenController getReplaceAttackScreenController() {
        return replaceAttackScreenController;
    }

    public BugemonRewardScreenController getBugemonRewardScreenController() {
        return bugemonRewardScreenController;
    }

    public FloorRewardScreenController getFloorRewardScreenController() {
        return floorRewardScreenController;
    }

    public void resetTeam(){
        this.teamManagementController.reset();
    }

    @Override
    public int getFloorNumber(){return this.towerFloorController.getFloorNumber();}

    @Override
    public Room getRoom(){
        return this.towerFloorController.getRoom();
    }

}
