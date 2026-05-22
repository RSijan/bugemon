package ulb.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ulb.controllers.bugedex.AddBugemonScreenController;
import ulb.controllers.bugedex.BugedexScreenController;
import ulb.controllers.combat.CombatController;
import ulb.controllers.combat.DefeatController;
import ulb.controllers.combat.VictoryController;
import ulb.controllers.reward.BugemonLevelUpRewardScreenController;
import ulb.controllers.reward.BugemonRewardScreenController;
import ulb.controllers.reward.FloorRewardScreenController;
import ulb.controllers.reward.ReplaceAttackScreenController;
import ulb.controllers.skilltree.SkillTreeController;
import ulb.controllers.team.EditTeamController;
import ulb.controllers.team.OnlineTeamSelectionController;
import ulb.controllers.team.TeamManagementController;
import ulb.controllers.tower.TowerFloorController;
import ulb.models.team.Team;
import ulb.models.tower.Room;

/**
 * Concrete implementation of the {@link IMetaController} interface.
 * <p>
 * This class functions as the central navigation authority of the application,
 * holding references to all specific scene controllers. It manages the lifecycle
 * of the primary JavaFX Stage and orchestrates transitions between screens by
 * mapping {@link Scenes} enums to their respective controller show methods.
 * As a {@link Singleton}, it ensures a single point of control for the game's
 * high-level flow and state transitions.
 * </p>
 */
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
    private final CombatController combatController;
    private final TeamManagementController teamManagementController;
    private final VictoryController victoryController;
    private final DefeatController defeatController;
    private final SkillTreeController skillTreeController;
    private final EditTeamController editTeamController;
    private final OnlineTeamSelectionController onlineTeamSelectionController;
    private final PlayOnlineScreenController playOnlineScreenController;
    private final LobbyScreenController lobbyScreenController;
    private final BugedexScreenController bugedexScreenController;
    private boolean shuttingDown = false;

    /**
     * Constructs a meta-controller using Guice Constructor Injection.
     */
    @SuppressWarnings("java:S107") // this warning does not support @com.google.inject.Inject, which should be exempted
    @Inject
    public MetaController(@Nullable Stage stage,
                          TowerFloorController towerFloorController,
                          TitleScreenController titleScreenController,
                          AddBugemonScreenController addBugemonScreenController,
                          BugemonRewardScreenController bugemonRewardScreenController,
                          ReplaceAttackScreenController replaceAttackScreenController,
                          FloorRewardScreenController floorRewardScreenController,
                          CombatController combatController,
                          TeamManagementController teamManagementController,
                          VictoryController victoryController,
                          DefeatController defeatController,
                          BugemonLevelUpRewardScreenController bugemonLevelUpRewardScreenController,
                          SkillTreeController skillTreeController,
                          EditTeamController editTeamController,
                          PlayOnlineScreenController playOnlineScreenController,
                          LobbyScreenController lobbyScreenController,
                          BugedexScreenController bugedexScreenController,
                          OnlineTeamSelectionController onlineTeamSelectionController) {
        this.stage = stage;
        this.towerFloorController = towerFloorController;
        this.titleScreenController = titleScreenController;
        this.addBugemonScreenController = addBugemonScreenController;
        this.bugemonRewardScreenController = bugemonRewardScreenController;
        this.replaceAttackScreenController = replaceAttackScreenController;
        this.floorRewardScreenController = floorRewardScreenController;
        this.combatController = combatController;
        this.teamManagementController = teamManagementController;
        this.victoryController = victoryController;
        this.defeatController = defeatController;
        this.bugemonLevelUpRewardScreenController = bugemonLevelUpRewardScreenController;
        this.skillTreeController = skillTreeController;
        this.editTeamController = editTeamController;
        this.onlineTeamSelectionController = onlineTeamSelectionController;
        this.playOnlineScreenController = playOnlineScreenController;
        this.lobbyScreenController = lobbyScreenController;
        this.bugedexScreenController = bugedexScreenController;
    }

    /**
     * Switches to the specified scene by showing the corresponding controller's view.
     *
     * @param scene the scene to switch to
     * @throws IllegalArgumentException if the scene is invalid
     */
    @Override
    public final void switchScene(@NonNull Scenes scene) throws IllegalArgumentException {
        switch (scene) {
            case TITLE_SCREEN -> this.titleScreenController.show(this.stage);
            case TOWER_FLOOR_SCREEN -> this.towerFloorController.show(this.stage);
            case TEAM_MANAGEMENT_SCREEN -> this.teamManagementController.show(this.stage);
            case ADD_BUGEMON_SCREEN -> this.addBugemonScreenController.show(this.stage);
            case COMBAT_SCREEN -> this.combatController.show(this.stage);
            case BUGEMON_REWARD_SCREEN -> this.bugemonRewardScreenController.show(this.stage);
            case FLOOR_REWARD_SCREEN -> this.floorRewardScreenController.show(this.stage);
            case REPLACE_ATTACK_SCREEN -> this.replaceAttackScreenController.show(this.stage);
            case DEFEAT_SCREEN -> this.defeatController.show(this.stage);
            case BUGEMON_LEVELUP_REWARD -> this.bugemonLevelUpRewardScreenController.show(this.stage);
            case SKILL_TREE_SCREEN -> this.skillTreeController.show(this.stage);
            case EDIT_TEAMS_SCREEN -> this.editTeamController.show(this.stage);
            case PLAY_ONLINE_SCREEN -> this.playOnlineScreenController.show(this.stage);
            case LOBBY_SCREEN ->  this.lobbyScreenController.show(this.stage);
            case BUGEDEX_SCREEN -> this.bugedexScreenController.show(this.stage);
            case ONLINE_TEAM_SELECTION_SCREEN -> this.onlineTeamSelectionController.show(this.stage);
            case VICTORY_SCREEN -> {
                this.victoryController.initVictoryScreen();
                this.victoryController.show(this.stage);
            }

            default -> throw new IllegalArgumentException("Unknown scene: " + scene);
        }
    }

    @Override
    public void selectTeam() {
        this.teamManagementController.reset();
        this.teamManagementController.prepareForNewGame();
        this.switchScene(Scenes.TEAM_MANAGEMENT_SCREEN);
    }

    @Override
    public void openTeamManagement() {
        this.teamManagementController.prepareForEdit();
        this.teamManagementController.continueButtonVisibility();
        this.switchScene(Scenes.TEAM_MANAGEMENT_SCREEN);
    }

    @Override
    public void startNewGame() { this.switchScene(Scenes.TOWER_FLOOR_SCREEN); }

    @Override
    public void editTeams() { this.switchScene(Scenes.EDIT_TEAMS_SCREEN); }

    @Override
    public void addBugemon() { this.switchScene(Scenes.ADD_BUGEMON_SCREEN); }

    @Override
    public void openBugedex() { this.switchScene(Scenes.BUGEDEX_SCREEN); }

    @Override
    public void onlineTeamSelection(String opponentId) {
        this.onlineTeamSelectionController.beginForOpponent(opponentId);
        this.switchScene(Scenes.ONLINE_TEAM_SELECTION_SCREEN);
    }

    @Override
    public void returnTitleScreen() { 
        this.resetCombatEngine();
        this.switchScene(Scenes.TITLE_SCREEN); 
    }

    @Override
    public void playOnline() { this.switchScene(Scenes.PLAY_ONLINE_SCREEN);}

    @Override
    public void lobbyScreen(String ip, int port) {

        this.lobbyScreenController.setLobbyAddress(ip, port);
        this.switchScene(Scenes.LOBBY_SCREEN);
    }

    @Override
    public void quit() {
        Platform.exit();
        System.exit(0);
    }

    @Override
    public void nextStep() {
        this.towerFloorController.roomCompleted();
        this.switchScene(Scenes.TOWER_FLOOR_SCREEN);
    }

    private boolean isNetworkCombat = false;

    @Override
    public void startCombat(Team playerTeam, Team enemyTeam) { 
        this.isNetworkCombat = false;
        this.combatController.startCombat(playerTeam, enemyTeam);
    }

    @Override
    public void startNetworkCombat(Team playerTeam, Team enemyTeam, long seed, String opponentId) {
        this.isNetworkCombat = true;
        this.combatController.startNetworkCombat(playerTeam, enemyTeam, seed, opponentId);
    }

    @Override
    public void resetCombatEngine() {
        this.combatController.resetCombatEngine();
    }

    @Override
    public void playerWonGame() {
        this.switchScene(Scenes.VICTORY_SCREEN);
    }

    @Override
    public void handleBugemonLevelUpRewards() {
        if (isNetworkCombat) {
            onCombatFinished(true);
            return;
        }
        this.switchScene(Scenes.BUGEMON_LEVELUP_REWARD);
    }

    @Override
    public void handleSessionCancelled() {
        if(!isNetworkCombat()){
            this.switchScene(Scenes.LOBBY_SCREEN);
        }
    }

    @Override
    public void handleApplicationClose(){
        shuttingDown = true;
        if(isNetworkCombat()) this.combatController.handleDisconnection();
        else {
            this.onlineTeamSelectionController.handleDisconnection();
        }
        this.lobbyScreenController.handleDisconnection();
    }

    @Override
    public void playerLostGame() {
        this.switchScene(Scenes.DEFEAT_SCREEN);
    }

    @Override
    public void onCombatFinished(boolean playerWon) {
        if (isNetworkCombat) {
            this.isNetworkCombat = false;
            this.switchScene(Scenes.LOBBY_SCREEN);
        } else {
            this.towerFloorController.onCombatFinished(playerWon);
        }
    }

    @Override
    public void accessSkillTree() {
        this.switchScene(Scenes.SKILL_TREE_SCREEN);
    }

    @Override
    public int getFloorNumber() {
        return this.towerFloorController.getFloorNumber();
    }

    @Override
    public Room getRoom() {
        return this.towerFloorController.getRoom();
    }

    @Override
    public boolean isNetworkCombat() {
        return isNetworkCombat;
    }

    @Override
    public boolean isShuttingDown() {
        return shuttingDown;
    }
}