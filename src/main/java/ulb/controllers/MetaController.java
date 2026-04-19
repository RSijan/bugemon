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
    private final CombatController controlledCombatController;
    private final TeamManagementController teamManagementController;
    private final VictoryController victoryController;
    private final DefeatController defeatController;
    private final SkillTreeController skillTreeController;
    private final EditTeamController editTeamController;
    private final BugedexScreenController bugedexScreenController;

    /**
     * Constructs a meta-controller by using the Builder pattern.
     */
    private MetaController(Builder builder) {
        this.stage = builder.stage;
        this.towerFloorController = builder.towerFloorController;
        this.titleScreenController = builder.titleScreenController;
        this.addBugemonScreenController = builder.addBugemonScreenController;
        this.bugemonRewardScreenController = builder.bugemonRewardScreenController;
        this.replaceAttackScreenController = builder.replaceAttackScreenController;
        this.floorRewardScreenController = builder.floorRewardScreenController;
        this.controlledCombatController = builder.controlledCombatController;
        this.teamManagementController = builder.teamManagementController;
        this.victoryController = builder.victoryController;
        this.defeatController = builder.defeatController;
        this.bugemonLevelUpRewardScreenController = builder.bugemonLevelUpRewardScreenController;
        this.skillTreeController = builder.skillTreeController;
        this.editTeamController = builder.editTeamController;
        this.bugedexScreenController = builder.bugedexScreenController; // <-- NOUVEAU
    }

    public static class Builder {
        @Inject @Nullable private Stage stage;
        @Inject private TowerFloorController towerFloorController;
        @Inject private TitleScreenController titleScreenController;
        @Inject private AddBugemonScreenController addBugemonScreenController;
        @Inject private BugemonRewardScreenController bugemonRewardScreenController;
        @Inject private ReplaceAttackScreenController replaceAttackScreenController;
        @Inject private FloorRewardScreenController floorRewardScreenController;
        @Inject private CombatController controlledCombatController;
        @Inject private TeamManagementController teamManagementController;
        @Inject private VictoryController victoryController;
        @Inject private DefeatController defeatController;
        @Inject private BugemonLevelUpRewardScreenController bugemonLevelUpRewardScreenController;
        @Inject private SkillTreeController skillTreeController;
        @Inject private EditTeamController editTeamController;
        @Inject private BugedexScreenController bugedexScreenController;

        public Builder withStage(Stage stage) {
            this.stage = stage;
            return this;
        }

        public Builder withTowerFloorController(TowerFloorController towerFloorController) {
            this.towerFloorController = towerFloorController;
            return this;
        }

        public Builder withTitleScreenController(TitleScreenController titleScreenController) {
            this.titleScreenController = titleScreenController;
            return this;
        }

        public Builder withAddBugemonScreenController(AddBugemonScreenController addBugemonScreenController) {
            this.addBugemonScreenController = addBugemonScreenController;
            return this;
        }

        public Builder withBugemonRewardScreenController(BugemonRewardScreenController bugemonRewardScreenController) {
            this.bugemonRewardScreenController = bugemonRewardScreenController;
            return this;
        }

        public Builder withReplaceAttackScreenController(ReplaceAttackScreenController replaceAttackScreenController) {
            this.replaceAttackScreenController = replaceAttackScreenController;
            return this;
        }

        public Builder withFloorRewardScreenController(FloorRewardScreenController floorRewardScreenController) {
            this.floorRewardScreenController = floorRewardScreenController;
            return this;
        }

        public Builder withControlledCombatController(CombatController controlledCombatController) {
            this.controlledCombatController = controlledCombatController;
            return this;
        }

        public Builder withTeamManagementController(TeamManagementController teamManagementController) {
            this.teamManagementController = teamManagementController;
            return this;
        }

        public Builder withVictoryController(VictoryController victoryController) {
            this.victoryController = victoryController;
            return this;
        }

        public Builder withDefeatController(DefeatController defeatController) {
            this.defeatController = defeatController;
            return this;
        }

        public Builder withBugemonLevelUpRewardScreenController(BugemonLevelUpRewardScreenController bugemonLevelUpRewardScreenController) {
            this.bugemonLevelUpRewardScreenController = bugemonLevelUpRewardScreenController;
            return this;
        }

        public Builder withSkillTreeController(SkillTreeController skillTreeController) {
            this.skillTreeController = skillTreeController;
            return this;
        }

        public Builder withEditTeamController(EditTeamController editTeamController) {
            this.editTeamController = editTeamController;
            return this;
        }

        public Builder withBugedexScreenController(BugedexScreenController bugedexScreenController) {
            this.bugedexScreenController = bugedexScreenController;
            return this;
        }

        public MetaController build() {
            return new MetaController(this);
        }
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
            case Scenes.TITLE_SCREEN -> this.titleScreenController.show(this.stage);
            case Scenes.TOWER_FLOOR_SCREEN -> this.towerFloorController.show(this.stage);
            case Scenes.TEAM_MANAGEMENT_SCREEN -> this.teamManagementController.show(this.stage);
            case ADD_BUGEMON_SCREEN -> this.addBugemonScreenController.show(this.stage);
            case Scenes.COMBAT_SCREEN -> this.controlledCombatController.show(this.stage);
            case Scenes.BUGEMON_REWARD_SCREEN -> this.bugemonRewardScreenController.show(this.stage);
            case Scenes.FLOOR_REWARD_SCREEN -> this.floorRewardScreenController.show(this.stage);
            case Scenes.REPLACE_ATTACK_SCREEN -> this.replaceAttackScreenController.show(this.stage);
            case Scenes.VICTORY_SCREEN -> {
                this.victoryController.initVictoryScreen();
                this.victoryController.show(this.stage);
            }
            case Scenes.DEFEAT_SCREEN -> this.defeatController.show(this.stage);
            case Scenes.BUGEMON_LEVELUP_REWARD -> this.bugemonLevelUpRewardScreenController.show(this.stage);
            case Scenes.SKILL_TREE_SCREEN -> this.skillTreeController.show(this.stage);
            case Scenes.EDIT_TEAMS_SCREEN -> this.editTeamController.show(this.stage);
            case Scenes.BUGEDEX_SCREEN -> this.bugedexScreenController.show(this.stage);
            default -> throw new IllegalArgumentException("Unknown scene: " + scene);
        }
    }

    /**
     * Initiates team selection by resetting the team management controller and switching to the team management screen.
     */
    @Override
    public void selectTeam() {
        this.teamManagementController.reset();
        this.teamManagementController.prepareForNewGame();
        this.switchScene(Scenes.TEAM_MANAGEMENT_SCREEN);
    }

    /**
     * Opens the team management screen WITHOUT resetting the current selection.
     */
    @Override
    public void openTeamManagement() {
        this.teamManagementController.prepareForEdit();
        this.teamManagementController.continueButtonVisibility();
        this.switchScene(Scenes.TEAM_MANAGEMENT_SCREEN);
    }


    /**
     * Starts a new game by switching to the tower floor screen.
     */
    @Override
    public void startNewGame() {
        this.switchScene(Scenes.TOWER_FLOOR_SCREEN);
    }

    /**
     * Switches to edit teams screen
     */
    @Override
    public void editTeams(){this.switchScene(Scenes.EDIT_TEAMS_SCREEN);}

    /**
     * Switches to the add bugemon screen.
     */
    @Override
    public void addBugemon() {
        this.switchScene(Scenes.ADD_BUGEMON_SCREEN);
    }

    @Override
    public void openBugedex() {
        this.switchScene(Scenes.BUGEDEX_SCREEN);
    }

    /**
     * Returns to the title screen.
     */
    @Override
    public void returnTitleScreen() {
        this.switchScene(Scenes.TITLE_SCREEN);
    }

    /**
     * Quits the application.
     */
    @Override
    public void quit() {
        Platform.exit();
        System.exit(0);
    }

    /**
     * Proceeds to the next step in the game, marking the current room as completed and switching back to the tower floor screen.
     */
    @Override
    public void nextStep() {
        towerFloorController.roomCompleted();
        this.switchScene(Scenes.TOWER_FLOOR_SCREEN);
    }

    /**
     * Handles the end of a combat by delegating to the tower floor controller.
     *
     * @param playerWon true if the player won the combat, false otherwise
     */
    @Override
    public void onCombatFinished(boolean playerWon) {
        towerFloorController.onCombatFinished(playerWon);
    }

    /**
     * Starts a combat with the given teams by delegating to the combat controller.
     *
     * @param playerTeam the player's team
     * @param enemyTeam the enemy team
     */
    @Override
    public void startCombat(Team playerTeam, Team enemyTeam) {
        controlledCombatController.startCombat(playerTeam, enemyTeam);
    }

    /**
     * Resets the combat engine by delegating to the combat controller.
     */
    @Override
    public void resetCombatEngine() {
        this.controlledCombatController.resetCombatEngine();
    }

    /**
     * Handles the player winning the game by switching to the victory screen.
     */
    @Override
    public void playerWonGame() {
        this.switchScene(Scenes.VICTORY_SCREEN);
    }

    /**
     * Handles bugemon level-up rewards by switching to the level-up reward screen.
     */
    @Override
    public void handleBugemonLevelUpRewards() {
        this.switchScene(Scenes.BUGEMON_LEVELUP_REWARD);
    }

    /**
     * Handles the player losing the game by switching to the defeat screen.
     */
    @Override
    public void playerLostGame() {
        this.switchScene(Scenes.DEFEAT_SCREEN);
    }

    /**
     * Retrieves the replace attack screen controller.
     *
     * @return the replace attack screen controller
     */
    public ReplaceAttackScreenController getReplaceAttackScreenController() {
        return replaceAttackScreenController;
    }

    /**
     * Retrieves the bugemon reward screen controller.
     *
     * @return the bugemon reward screen controller
     */
    public BugemonRewardScreenController getBugemonRewardScreenController() {
        return bugemonRewardScreenController;
    }

    /**
     * Retrieves the floor reward screen controller.
     *
     * @return the floor reward screen controller
     */
    public FloorRewardScreenController getFloorRewardScreenController() {
        return floorRewardScreenController;
    }

    /**
     * Retrieves the current floor number from the tower floor controller.
     *
     * @return the floor number
     */
    @Override
    public int getFloorNumber() {
        return this.towerFloorController.getFloorNumber();
    }

    @Override
    public void accessSkillTree() {
        this.switchScene(Scenes.SKILL_TREE_SCREEN);
    }

    /**
     * Retrieves the current room from the tower floor controller.
     *
     * @return the current room
     */
    @Override
    public Room getRoom() {
        return this.towerFloorController.getRoom();
    }
}