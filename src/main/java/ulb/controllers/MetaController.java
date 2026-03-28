package ulb.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ulb.config.Config;
import ulb.controllers.combat.AutoCombatController;
import ulb.controllers.combat.ControlledCombatController;
import ulb.controllers.combat.DefeatController;
import ulb.controllers.combat.VictoryController;
import ulb.controllers.reward.BugemonRewardScreenController;
import ulb.controllers.reward.FloorRewardScreenController;
import ulb.controllers.reward.ReplaceAttackScreenController;
import ulb.controllers.team.TeamManagementController;
import ulb.controllers.tower.FloorNumberController;
import ulb.controllers.tower.TowerFloorController;
import ulb.models.team.Team;
import ulb.models.tower.Floor;

@Singleton
public class MetaController implements IMetaController {
    private final Stage stage;

    private final TowerFloorController towerFloorController;
    private final TitleScreenController titleScreenController;
    private final BugemonRewardScreenController bugemonRewardScreenController;
    private final ReplaceAttackScreenController replaceAttackScreenController;
    private final FloorRewardScreenController floorRewardScreenController;
    private final AutoCombatController autoCombatController;
    private final ControlledCombatController controlledCombatController;
    private final TeamManagementController teamManagementController;
    private final VictoryController victoryController;
    private final DefeatController defeatController;
    private final FloorNumberController floorNumberController;
    private Floor floor;


    @Inject
    public MetaController(@Nullable Stage stage, TowerFloorController towerFloorController, TitleScreenController titleScreenController, BugemonRewardScreenController bugemonRewardScreenController, ReplaceAttackScreenController replaceAttackScreenController, FloorRewardScreenController floorRewardScreenController, AutoCombatController autoCombatController, ControlledCombatController controlledCombatController, TeamManagementController teamManagementController, VictoryController victoryController, DefeatController defeatController, FloorNumberController floorNumberController) {
        this.stage = stage;
        this.towerFloorController = towerFloorController;
        this.floor = this.towerFloorController.getFloor();
        this.floorNumberController = floorNumberController;
        this.titleScreenController = titleScreenController;
        this.bugemonRewardScreenController = bugemonRewardScreenController;
        this.replaceAttackScreenController = replaceAttackScreenController;
        this.floorRewardScreenController = floorRewardScreenController;
        this.autoCombatController = autoCombatController;
        this.controlledCombatController = controlledCombatController;
        this.teamManagementController = teamManagementController;
        this.victoryController = victoryController;
        this.defeatController = defeatController;
    }

    @Override
    public final void switchScene(@NonNull Scenes scene) {
        switch (scene) {
            case Scenes.TITLE_SCREEN ->
                this.titleScreenController.show(this.stage);
            case Scenes.FLOOR_NUMBER_SCREEN ->
                    this.floorNumberController.show(this.stage);
            case Scenes.TOWER_FLOOR_SCREEN ->
                this.towerFloorController.show(this.stage);
            case Scenes.TEAM_MANAGEMENT_SCREEN ->
                    this.teamManagementController.show(this.stage);
            case Scenes.AUTO_COMBAT_SCREEN ->
                this.autoCombatController.show(this.stage);
            case Scenes.CONTROLLED_COMBAT_SCREEN ->
                this.controlledCombatController.show(this.stage);
            case Scenes.BUGEMON_REWARD_SCREEN ->
                    this.bugemonRewardScreenController.show(this.stage);
            case Scenes.FLOOR_REWARD_SCREEN ->
                    this.floorRewardScreenController.show(this.stage);
            case Scenes.REPLACE_ATTACK_SCREEN ->
                    this.replaceAttackScreenController.show(this.stage);
            case Scenes.VICTORY_SCREEN ->
                    this.victoryController.show(this.stage);
            case Scenes.DEFEAT_SCREEN ->
                    this.defeatController.show(this.stage);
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
    public void showFloorNumber(){
        this.switchScene(Scenes.FLOOR_NUMBER_SCREEN);
    }

    @Override
    public void showMenuGame() {
        System.out.println("floor = " + this.towerFloorController.getFloor().getFloorName());
        this.switchScene(Scenes.TOWER_FLOOR_SCREEN);
    }

    @Override
    public void quit() {
        Platform.exit();
        System.exit(0);
    }

    @Override
    public void nextStep() throws Exception {
        towerFloorController.roomCompleted();
    }

    @Override
    public void onCombatFinished() throws Exception {
        towerFloorController.onCombatFinished();
        this.floor = towerFloorController.getFloor();
    }

    @Override
    public void startCombat(Team playerTeam, Team enemyTeam) throws Exception {
        if (Config.COMBAT_IS_AUTO) {
            autoCombatController.startCombat(playerTeam, enemyTeam);
        } else {
            controlledCombatController.startCombat(playerTeam, enemyTeam);
        }
    }

    public void resetCombatEngine() {
        if (Config.COMBAT_IS_AUTO) {
            this.autoCombatController.resetCombatEngine();
        } else {
            this.controlledCombatController.resetCombatEngine();
        }
    }

    public boolean playerWonLastCombat() {
        if (Config.COMBAT_IS_AUTO) {
            return this.autoCombatController.playerWon();
        }
        return this.controlledCombatController.playerWon();
    }

    public void playerWonGame(){
        this.switchScene(Scenes.VICTORY_SCREEN);
    }
    public void playerLostGame(){
        this.switchScene(Scenes.DEFEAT_SCREEN);
    }

    public String getFloorName(){
        return this.floor.getFloorName();
    }
}
