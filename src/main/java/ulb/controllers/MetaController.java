package ulb.controllers;


import javafx.application.Platform;
import javafx.stage.Stage;
import ulb.controllers.combat.DefeatController;
import ulb.controllers.combat.VictoryController;
import ulb.models.team.Team;
import ulb.config.Config;
import ulb.controllers.reward.BugemonRewardScreenController;
import ulb.controllers.reward.FloorRewardScreenController;
import ulb.controllers.reward.ReplaceAttackScreenController;
import ulb.controllers.tower.FloorController;
import ulb.controllers.combat.AutoCombatController;
import ulb.PlayerState;
import ulb.controllers.combat.ControlledCombatController;
import ulb.controllers.team.TeamManagementController;

public class MetaController {

    public enum Scenes {
        TITLE_SCREEN,
        TEAM_MANAGEMENT_SCREEN,
        ADD_BUGEMON_SCREEN, // todo verifier
        FLOOR_TEXT_SCREEN,
        AUTO_COMBAT_SCREEN,
        CONTROLLED_COMBAT_SCREEN,
        FLOOR_REWARD_SCREEN,
        BUGEMON_REWARD_SCREEN,
        REPLACE_ATTACK_SCREEN,
        DEFEAT_SCREEN,
        VICTORY_SCREEN
    }

    private final Stage stage;

    private final FloorController floorController;
    private final TitleScreenController titleScreenController;
    private final AddBugemonScreenController addBugemonScreenController;
    private final BugemonRewardScreenController bugemonRewardScreenController;
    private final ReplaceAttackScreenController replaceAttackScreenController;
    private final FloorRewardScreenController floorRewardScreenController;
    private final AutoCombatController autoCombatController;
    private final ControlledCombatController controlledCombatController;
    private final TeamManagementController teamManagementController;
    private final VictoryController victoryController;
    private final DefeatController defeatController;


    public MetaController(Stage stage) throws Exception {
        this.stage = stage;
        PlayerState playerState = PlayerState.getInstance();

        this.titleScreenController = new TitleScreenController(this);
        this.addBugemonScreenController = new AddBugemonScreenController(this);//todo reprendre ici
        this.floorController = new FloorController(this, playerState);
        this.bugemonRewardScreenController = new BugemonRewardScreenController(this);
        this.floorRewardScreenController = new FloorRewardScreenController(this);
        this.replaceAttackScreenController = new ReplaceAttackScreenController(this);
        this.autoCombatController = new AutoCombatController(this, playerState);
        this.controlledCombatController = new ControlledCombatController(this, playerState);
        this.teamManagementController = new TeamManagementController(this, playerState);
        this.victoryController = new VictoryController(this);
        this.defeatController = new DefeatController(this);
    }

    public final void switchScene(Scenes scene) {
        switch (scene) {
            case Scenes.TITLE_SCREEN -> this.titleScreenController.show(this.stage);
            case Scenes.TEAM_MANAGEMENT_SCREEN -> this.teamManagementController.show(this.stage);
            case ADD_BUGEMON_SCREEN -> this.addBugemonScreenController.show(this.stage);
            case Scenes.FLOOR_TEXT_SCREEN -> this.floorController.show(this.stage);
            case Scenes.AUTO_COMBAT_SCREEN -> this.autoCombatController.show(this.stage);
            case Scenes.CONTROLLED_COMBAT_SCREEN -> this.controlledCombatController.show(this.stage);
            case Scenes.BUGEMON_REWARD_SCREEN -> this.bugemonRewardScreenController.show(this.stage);
            case Scenes.FLOOR_REWARD_SCREEN -> this.floorRewardScreenController.show(this.stage);
            case Scenes.REPLACE_ATTACK_SCREEN -> this.replaceAttackScreenController.show(this.stage);
            case Scenes.VICTORY_SCREEN -> this.victoryController.show(this.stage);
            case Scenes.DEFEAT_SCREEN -> this.defeatController.show(this.stage);
            default -> throw new IllegalArgumentException("Invalid scene");
        }
    }


    public void selectTeam() {
        this.teamManagementController.reset();
        this.switchScene(Scenes.TEAM_MANAGEMENT_SCREEN);
    }

    public void startNewGame() {
        this.switchScene(Scenes.FLOOR_TEXT_SCREEN);
    }

    public void addBugemon() {
        this.switchScene(Scenes.ADD_BUGEMON_SCREEN);
    } //TODO utiliser

    public boolean isAutoCombatFinished() {
        return this.autoCombatController.isCombatFinished();
    }

    public void quit() {
        Platform.exit();
        System.exit(0);
    }

    public void nextStep() throws Exception {
        floorController.compensationTaked();
    }

    public void onCombatFinished() throws Exception {
        floorController.onCombatFinished();
    }

    public void startCombat(Team playerTeam, Team enemyTeam) throws Exception{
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
    public void playerLoseGame(){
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


}
