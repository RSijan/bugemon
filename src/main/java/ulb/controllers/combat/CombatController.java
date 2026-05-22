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
import ulb.network.ClientNetworkListener;
import ulb.network.combat.NetworkCombatEngine;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.combat.AbandonCombatMessage;
import ulb.network.messages.combat.CombatActionMessage;
import ulb.network.messages.dto.CombatActionDTO;
import ulb.network.service.NetworkService;
import ulb.repositories.AttackRepository;
import ulb.repositories.GameObjectRepository;
import ulb.services.skilltree.PassiveSkillService;
import ulb.services.combat.CombatOutcomeService;
import ulb.services.combat.CombatSessionService;
import ulb.services.network.CombatActionRetriever;
import ulb.utils.PopupUtils;
import ulb.views.combat.CombatView;
import ulb.views.combat.EffectivenessHint;
import ulb.models.combat.actions.CombatAction;
import javafx.application.Platform;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Controller responsible for managing the logic and flow of combat.
 * <p>
 * It acts as a mediator between the {@link CombatEngine} and the
 * {@link CombatView},
 * handling user inputs, processing turns, and reporting outcomes to the
 * {@link IMetaController}.
 * </p>
 */
@Singleton
public class CombatController extends Controller<CombatView> implements CombatView.Listener, ClientNetworkListener {
    private final PlayerState playerState;
    private final CombatSessionService combatSessionService;
    private final CombatOutcomeService combatOutcomeService;
    private final PassiveSkillService passiveSkillService;
    private final AttackRepository attackRepo;
    private final GameObjectRepository itemRepo;
    private final NetworkService networkService;
    private CombatEngine controlledCombatEngine;
    private Team playerTeam;
    private Team enemyTeam;
    private Inventory playerInventory;

    private boolean isNetworkCombat = false;
    private boolean waitingForOpponent = false;
    private String opponentId = null;

    public record CombatRepositories(
            AttackRepository attackRepo,
            GameObjectRepository itemRepo
    ) {
        @Inject
        public CombatRepositories {
            // Compact constructor used for dependency injection; fields are assigned automatically.
        }
    }

    public record CombatLogicServices(
            CombatSessionService sessionService,
            CombatOutcomeService outcomeService,
            PassiveSkillService passiveSkillService
    ) {
        @Inject
        public CombatLogicServices {
            // Compact constructor used for dependency injection; fields are assigned automatically.
        }
    }

    /**
     * Constructs a combat controller by injecting the necessary dependencies.
     * Initializes the view, player state, and combat engine.
     *
     * @param metaController the meta controller for managing scene transitions
     * @param playerState    the player's state, including inventory and team
     * @throws IOException if an error occurs during view initialization
     */
    @Inject
    public CombatController(
            IMetaController metaController,
            PlayerState playerState,
            CombatLogicServices combatLogicServices,
            CombatRepositories combatRepositories, NetworkService networkService) throws IOException {
        super(metaController, new CombatView());
        this.networkService = networkService;
        this.view.setListener(this);
        this.playerState = playerState;
        this.combatSessionService = combatLogicServices.sessionService();
        this.combatOutcomeService = combatLogicServices.outcomeService();
        this.passiveSkillService = combatLogicServices.passiveSkillService();
        this.attackRepo = combatRepositories.attackRepo();
        this.itemRepo = combatRepositories.itemRepo();
        this.controlledCombatEngine = combatSessionService.createCombatEngine();

        networkService.addObserver(this);
    }

    /**
     * Initialises and starts a combat session.
     *
     * @param playerTeam the player's team
     * @param enemyTeam  the opposing team
     */
    public void startCombat(Team playerTeam, Team enemyTeam) {
        this.isNetworkCombat = false;
        this.opponentId = null;
        this.waitingForOpponent = false;
        this.playerTeam = playerTeam;
        this.enemyTeam = enemyTeam;
        this.playerInventory = playerState.getInventory();
        combatSessionService.preparePlayerTeam(playerTeam);
        combatSessionService.initializeCombatSession(controlledCombatEngine, playerTeam, enemyTeam,
                this.playerInventory);

        view.initializeUI();
    }

    public void startNetworkCombat(Team playerTeam, Team enemyTeam, long seed, String opponentId) {
        this.isNetworkCombat = true;
        this.opponentId = opponentId;
        this.waitingForOpponent = false;
        this.controlledCombatEngine = new NetworkCombatEngine(seed);
        this.playerTeam = playerTeam;
        this.enemyTeam = enemyTeam;
        this.playerInventory = playerState.getInventory();
        combatSessionService.preparePlayerTeam(playerTeam);
        combatSessionService.initializeCombatSession(controlledCombatEngine, playerTeam, enemyTeam,
                this.playerInventory);

        view.initializeUI();
    }

    private void onNetworkActionReceived(CombatActionMessage message) {
        if (!isNetworkCombat || !(controlledCombatEngine instanceof NetworkCombatEngine netEngine))
            return;

        CombatActionRetriever retriever = new CombatActionRetriever(
                netEngine.getLogger(),
                netEngine.getEffectProcessor(),
                passiveSkillService, attackRepo, itemRepo);

        CombatAction opponentAction = retriever.retrieveCombatActionFromMessage(message, playerTeam, enemyTeam, false);

        boolean wasWaitingForSwitch = netEngine.isWaitingForSwitch();

        netEngine.setPlayerAction(enemyTeam.getPlayerId(), opponentAction);

        if (wasWaitingForSwitch && !netEngine.isWaitingForSwitch()) {
            Platform.runLater(view::resumeProcessing);
        } else {
            checkAndProcessNetworkRound(netEngine);
        }
    }

    private void checkAndProcessNetworkRound(NetworkCombatEngine netEngine) {
        if (netEngine.areBothActionsReady()) {
            this.waitingForOpponent = false;
            netEngine.processNetworkRound();
            Platform.runLater(view::resumeProcessing);
        }
    }

    @Override
    public void abandonCombat() {
        if (isNetworkCombat && opponentId != null) {
            networkService.sendMessage(new AbandonCombatMessage(opponentId, playerState.getPlayerId()));
            if(!metaController.isShuttingDown()) metaController.playerLostGame();
        } else {
            endCombat();
        }
    }

    /**
     * Ends the combat and delegates the outcome to the meta-controller.
     */
    public void endCombat() {
        if (controlledCombatEngine.hasPlayerWon()) {
            combatOutcomeService.applyPostCombatRegenIfEnabled(playerTeam);
            metaController.playerWonGame();
        } else {
            metaController.playerLostGame();
        }
    }

    /**
     * Resets the combat engine, discarding any ongoing combat state.
     */
    public void resetCombatEngine() {
        controlledCombatEngine = combatSessionService.createCombatEngine();
        playerTeam = null;
        enemyTeam = null;
        playerInventory = null;
        isNetworkCombat = false;
        opponentId = null;
    }

    // ── Player actions ──

    @Override
    public boolean isWaitingForOpponent() {
        if (controlledCombatEngine.isWaitingForSwitch() && getActivePlayerBugemon() != null
                && getActivePlayerBugemon().isAlive()) {
            return true;
        }
        return waitingForOpponent;
    }

    /**
     * Queues an attack for the current player turn.
     */
    public void executeAttack(Attack attack) {
        controlledCombatEngine.queuePlayerAttack(attack);
        if (isNetworkCombat) {
            this.waitingForOpponent = true;
            CombatActionDTO dto = new CombatActionDTO(CombatActionDTO.ActionType.ATTACK,
                    playerTeam.getActiveBugemon().getId(), enemyTeam.getActiveBugemon().getId(), attack.getId(),
                    opponentId);
            networkService.sendMessage(new CombatActionMessage(dto));
            checkAndProcessNetworkRound((NetworkCombatEngine) controlledCombatEngine);
        }
    }

    /**
     * Queues a Bugémon switch for the current player turn.
     */
    public void executeSwitch(Bugemon target) {
        boolean isForced = controlledCombatEngine.isWaitingForSwitch();
        controlledCombatEngine.queuePlayerBugemonSwitch(target);
        if (isNetworkCombat) {
            if (!isForced) {
                this.waitingForOpponent = true;
            }
            CombatActionDTO dto = new CombatActionDTO(CombatActionDTO.ActionType.SWITCH, target.getId(), null, null,
                    opponentId);
            networkService.sendMessage(new CombatActionMessage(dto));
            checkAndProcessNetworkRound((NetworkCombatEngine) controlledCombatEngine);
        }
    }

    /**
     * Queues an item usage for the current player turn.
     */
    public void executeItem(GameObject object) {
        controlledCombatEngine.queuePlayerItem(object);
        if (isNetworkCombat) {
            this.waitingForOpponent = true;
            CombatActionDTO dto = new CombatActionDTO(CombatActionDTO.ActionType.USE_ITEM,
                    playerTeam.getActiveBugemon().getId(), enemyTeam.getActiveBugemon().getId(), object.getId(),
                    opponentId);
            networkService.sendMessage(new CombatActionMessage(dto));
            checkAndProcessNetworkRound((NetworkCombatEngine) controlledCombatEngine);
        }
    }

    // ── Combat state queries ──
    /**
     * Advances the combat by one step, processing all queued player actions and
     * enemy responses.
     *
     * @return the resulting combat step containing all actions and outcomes of this
     *         turn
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
        return combatSessionService.getPlayerAttacks(playerTeam);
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
        return controlledCombatEngine.isWaitingForSwitch()
                && (getActivePlayerBugemon() == null || !getActivePlayerBugemon().isAlive());
    }

    /**
     * Returns the display name of every Bugémon in the player's team.
     */
    public List<String> getPlayerTeamNames() {
        return combatSessionService.getPlayerTeamDisplayNames(playerTeam);
    }

    @Override
    public EffectivenessHint getEffectivenessHint(Attack attack, Bugemon enemy) {
        if (attack == null || enemy == null) {
            return new EffectivenessHint("", "");
        }

        float multiplier = attack.effectivenessAgainst(enemy);
        if (multiplier == 1.5f) {
            return new EffectivenessHint(
                    "Cette attaque est super efficace !",
                    "-fx-text-fill:green;-fx-font-weight:bold;-fx-font-size:16px;"
            );
        } else if (multiplier == 0.75f) {
            return new EffectivenessHint(
                    "Ce n'est pas très efficace...",
                    "-fx-text-fill:red;-fx-font-weight:bold;-fx-font-size:16px;"
            );
        }

        return new EffectivenessHint(
                "...",
                "-fx-text-fill:grey;-fx-font-weight:bold;-fx-font-size:16px;"
        );
    }

    @Override
    public void onMessageReceived(NetworkMessage message) {
        if (message instanceof CombatActionMessage c && isNetworkCombat) {
            onNetworkActionReceived(c);
        } else if (message instanceof AbandonCombatMessage combatAbandonMsg && isNetworkCombat) {
            handleCombatEnd(combatAbandonMsg);
        }
    }

    /**
     * Handles the end of an online combat.
     *
     * <p>
     * Determines whether the local player won or lost
     * based on the received {@link AbandonCombatMessage},
     * then forwards the result to the meta controller.
     * </p>
     *
     * @param message the received abandon combat message
     */
    private void handleCombatEnd(AbandonCombatMessage message) {
        String localPlayerId = playerState.getPlayerId();
        boolean playerLose = localPlayerId.equals(message.getAbandoningPlayerId());
        if(!playerLose){
            PopupUtils.showInfo("Combat terminé", "Victoire","Votre adversaire a abandonné.");
            metaController.playerWonGame();
        }
    }

    public void handleDisconnection() {
        if (networkService.isConnected()) {
            abandonCombat();
        }
    }

    @Override
    public void onDisconnected() {
        /* Handled elsewhere */ }
}
