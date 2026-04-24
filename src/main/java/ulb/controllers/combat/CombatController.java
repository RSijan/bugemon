package ulb.controllers.combat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.gameobject.GameObject;
import ulb.models.gameobject.Inventory;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.combat.CombatEngine;
import ulb.models.combat.CombatStep;
import ulb.models.team.Team;
import ulb.services.PassiveSkillService;
import ulb.utils.Log;
import ulb.views.combat.CombatView;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Controller responsible for managing the logic and flow of combat.
 * <p>
 * It acts as a mediator between the {@link CombatEngine} and the {@link CombatView},
 * handling user inputs, processing turns, and reporting outcomes to the {@link IMetaController}.
 * </p>
 */
@Singleton
public class CombatController extends Controller<CombatView> implements CombatView.Listener {
    private static final Log LOG = new Log(CombatController.class);
    private final PlayerState playerState;
    private CombatEngine controlledCombatEngine;
    private Team playerTeam;
    private Team enemyTeam;
    private Inventory playerInventory;
    private final PassiveSkillService passiveSkillService;

    /**
     * Constructs a combat controller by injecting the necessary dependencies.
     * Initializes the view, player state, and combat engine.
     *
     * @param metaController the meta controller for managing scene transitions
     * @param playerState the player's state, including inventory and team
     * @throws IOException if an error occurs during view initialization
     */
    @Inject
    public CombatController(IMetaController metaController, PlayerState playerState, PassiveSkillService passiveSkillService) throws IOException {
        super(metaController, new CombatView());
        this.view.setListener(this);
        this.playerState = playerState;
        this.controlledCombatEngine = new CombatEngine();
        this.passiveSkillService = passiveSkillService;
    }

    /**
     * Initialises and starts a combat session.
     *
     * @param playerTeam the player's team
     * @param enemyTeam  the opposing team
     */
    public void startCombat(Team playerTeam, Team enemyTeam) {
        this.playerTeam = playerTeam;
        this.enemyTeam = enemyTeam;
        this.playerInventory = playerState.getInventory();
        preparePlayerTeam();
        controlledCombatEngine.setPlayerTeam(playerTeam);
        controlledCombatEngine.setEnemyTeam(enemyTeam);
        controlledCombatEngine.initializeInventory(this.playerInventory);
        controlledCombatEngine.initializeSkillTreeBonuses(this.passiveSkillService);

        view.initializeUI();
    }

    /**
     * Ends the combat and delegates the outcome to the meta-controller.
     */
    public void endCombat() {
        if (controlledCombatEngine.hasPlayerWon()) {
            int regenPercent = passiveSkillService.getPostCombatRegenPercentage();
            if (regenPercent > 0) {
                for (Bugemon bugemon : playerTeam.getMembers()) {
                    if (bugemon.isAlive()) {
                        int healAmount = (bugemon.getMaxHP() * regenPercent) / 100;
                        bugemon.heal(healAmount);
                        LOG.log(bugemon.getName() + " has healed " + healAmount + " due to skill tree bonuses.");
                    }
                }
            }
            metaController.playerWonGame();
        } else {
            metaController.playerLostGame();
        }
    }

    /**
     * Resets the combat engine, discarding any ongoing combat state.
     */
    public void resetCombatEngine() {
        controlledCombatEngine = new CombatEngine();
        playerTeam = null;
        enemyTeam = null;
        playerInventory = null;
    }

    // ── Player actions ──
    /**
     * Queues an attack for the current player turn.
     */
    public void executeAttack(Attack attack) {
        controlledCombatEngine.queuePlayerAttack(attack);
    }

    /**
     * Queues a Bugémon switch for the current player turn.
     */
    public void executeSwitch(Bugemon target) {
        controlledCombatEngine.queuePlayerBugemonSwitch(target);
    }

    /**
     * Queues an item usage for the current player turn.
     */
    public void executeItem(GameObject object) {
        controlledCombatEngine.queuePlayerItem(object);
    }

    // ── Private helpers ──
    /**
     * Resets combat-participation flags for the whole team and marks the active
     * member.
     */
    private void preparePlayerTeam() {
        playerTeam.resetCombatParticipationForAll();
        Bugemon activeBugemon = playerTeam.getActiveBugemon();
        if (activeBugemon == null)
            return;
        activeBugemon.markCombatParticipation();
        LOG.log("Starting combat – level " + activeBugemon.getLevel() + ", xp " + activeBugemon.getXp());
    }

    // ── Combat state queries ──
    /**
     * Advances the combat by one step, processing all queued player actions and enemy responses.
     *
     * @return the resulting combat step containing all actions and outcomes of this turn
     */
    public CombatStep getNextStep() {
        return controlledCombatEngine.nextStep();
    }

    /**
     * Retrieves the currently active Bugémon for the player.
     */
    public Bugemon getActivePlayerBugemon() {
        return playerTeam.getActiveBugemon();
    }

    /**
     * Retrieves the currently active Bugémon for the enemy.
     */
    public Bugemon getActiveEnemyBugemon() {
        return enemyTeam.getActiveBugemon();
    }

    /**
     * Returns all members of the player's team.
     */
    public List<Bugemon> getPlayerTeamBugemon() {
        return playerTeam.getMembers();
    }

    /**
     * Returns the move-set of the player's currently active Bugémon.
     */
    public List<Attack> getPlayerAttacks() {
        return playerTeam.getPlayerAttacks();
    }

    /**
     * Returns the player's inventory as an item-to-quantity map.
     */
    public Map<GameObject, Integer> getInventoryMap() {
        return playerInventory.getInventory();
    }

    /**
     * Returns {@code true} if the combat has finished.
     */
    public boolean isCombatFinished() {
        return controlledCombatEngine.isCombatFinished();
    }

    /**
     * Returns {@code true} if the engine is waiting for the player to choose a
     * replacement.
     */
    public boolean isForcedSwitch() {
        return controlledCombatEngine.isWaitingForSwitch();
    }

    /**
     * Returns the display name of every Bugémon in the player's team.
     */
    public List<String> getPlayerTeamNames() {
        return getPlayerTeamBugemon().stream().map(b -> b.getName() + " (Lv. " + b.getLevel() + ")").toList();
    }
}
