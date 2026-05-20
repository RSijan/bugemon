package ulb.controllers.team;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.application.Platform;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.controllers.Scenes;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.BugemonSelector;
import ulb.models.team.Team;
import ulb.network.ClientNetworkListener;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.combat.CombatStartMessage;
import ulb.network.messages.match.GameSessionCancelledMessage;
import ulb.network.messages.match.TeamReadyMessage;
import ulb.network.service.NetworkService;
import ulb.repositories.AttackRepository;
import ulb.services.network.TeamDtoMapper;
import ulb.services.network.TeamMapper;
import ulb.utils.PopupUtils;
import ulb.views.team.TeamManagementView;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Controller for the online team selection screen.
 * Sends TEAM_READY to the server and waits for COMBAT_START to launch combat.
 */
@Singleton
public class OnlineTeamSelectionController extends Controller<TeamManagementView>
        implements TeamManagementView.Listener, ClientNetworkListener {

    private final BugemonSelector bugemonSelector;
    private final AttackRepository attackRepository;
    private final NetworkService networkService;

    private String opponentId;
    private boolean readyLocked;

    /**
     * Initializes the controller with necessary dependencies and subscribes to network events.
     */
    @Inject
    public OnlineTeamSelectionController(
            IMetaController metaController,
            BugemonSelector bugemonSelector,
            AttackRepository attackRepository, NetworkService networkService) throws IOException {
        super(metaController, new TeamManagementView());
        this.bugemonSelector = bugemonSelector;
        this.attackRepository = attackRepository;
        this.networkService = networkService;

        this.view.setListener(this);

        // Register once; handler runs on JavaFX thread when available.
        networkService.addObserver(this);
    }

    /**
     * Called by the meta-controller right before switching to this scene.
     */
    public void beginForOpponent(String opponentId) {
        this.opponentId = opponentId;
        this.readyLocked = false;
        this.bugemonSelector.reset();
    }

    /**
     * Adapts the UI for online multiplayer
     */
    @Override
    public void beforeShow() {
        // Reuse the existing team selection UI, but adapt it to online "Ready" flow.
        view.setPersistenceButtonsVisible(false);
        view.setContinueButtonText("Prêt");
        view.reset();

        view.setContinueButtonEnabled(!readyLocked && !bugemonSelector.getCurrentTeam().isEmpty());
    }

    @Override
    public List<Bugemon> getCurrentTeam() {
        return bugemonSelector.getCurrentTeamMembers();
    }

    @Override
    public Map<Bugemon, Boolean> getBugedex() {
        return bugemonSelector.getAvailableBugemons();
    }

    @Override
    public boolean isSelected(Bugemon b) {
        return bugemonSelector.isSelected(b);
    }

    @Override
    public boolean removeBugemon(Bugemon b) {
        boolean ok = bugemonSelector.unselectBugemon(b);
        view.reset();
        view.setContinueButtonEnabled(!readyLocked && !bugemonSelector.getCurrentTeam().isEmpty());
        return ok;
    }

    @Override
    public boolean addBugemon(Bugemon b) {
        boolean ok = bugemonSelector.selectBugemon(b);
        view.reset();
        view.setContinueButtonEnabled(!readyLocked && !bugemonSelector.getCurrentTeam().isEmpty());
        return ok;
    }

    /**
     * Locks the player's team selection and notifies the opponent that they are ready to fight.
     */
    @Override
    public void confirmTeam() {
        if (opponentId == null || opponentId.isBlank()) {
            // Minimal feedback: disable the button by locking ready.
            readyLocked = true;
            view.setContinueButtonEnabled(false);
            return;
        }

        Team selected = bugemonSelector.getCurrentTeam();
        if (selected == null || selected.isEmpty()) {
            return;
        }

        readyLocked = true;
        view.setContinueButtonEnabled(false);

        networkService.sendMessage(new TeamReadyMessage(
                opponentId,
                (selected.getName() == null || selected.getName().isBlank()) ? "Online Team" : selected.getName(),
                TeamDtoMapper.toBugemonDTOs(selected)));
    }

    /**
     * Cancels the session with the opponent before navigating back to the lobby or title screen.
     */
    @Override
    public void returnTitleScreen() {
        if (opponentId != null) {
            networkService.sendMessage(new GameSessionCancelledMessage(opponentId, networkService.getLocalPlayerId()));
            metaController.switchScene(Scenes.LOBBY_SCREEN);
        } else {
            metaController.returnTitleScreen();
        }
    }

    @Override
    public List<String> getSavedTeams() {
        // Not used in online mode (save/load hidden). Return empty list.
        return List.of();
    }

    @Override
    public boolean saveTeam(String name) {
        return false;
    }

    @Override
    public boolean loadTeam(String name) {
        return false;
    }

    /**
     * Parses the received synchronized teams, identifies the local vs enemy team,
     * and launches the network combat scene.
     */
    private void onCombatStart(CombatStartMessage start) {
        if (start.getPlayer1Team() == null || start.getPlayer2Team() == null) {
            return;
        }

        Team team1 = TeamMapper.toTeam(start.getPlayer1TeamName(), start.getPlayer1Team(), attackRepository);
        Team team2 = TeamMapper.toTeam(start.getPlayer2TeamName(), start.getPlayer2Team(), attackRepository);

        // We can infer the local side from the opponentId embedded in the message.
        String opponentIdFromMessage = start.getTargetPlayerId();

        Team myTeam;
        Team enemyTeam;

        if (opponentIdFromMessage != null && opponentIdFromMessage.equals(start.getPlayer1Id())) {
            // Opponent is player1 => local is player2
            myTeam = team2;
            enemyTeam = team1;
        } else {
            // Default: local is player1
            myTeam = team1;
            enemyTeam = team2;
        }

        myTeam.setPlayerId(opponentIdFromMessage != null && opponentIdFromMessage.equals(start.getPlayer1Id())
                ? start.getPlayer2Id()
                : start.getPlayer1Id());
        enemyTeam.setPlayerId(opponentIdFromMessage != null && opponentIdFromMessage.equals(start.getPlayer1Id())
                ? start.getPlayer1Id()
                : start.getPlayer2Id());

        metaController.switchScene(Scenes.COMBAT_SCREEN);
        metaController.startNetworkCombat(myTeam, enemyTeam, start.getRandomSeed(), opponentIdFromMessage);
    }

    @Override
    public void onMessageReceived(NetworkMessage message) {
        if (message instanceof CombatStartMessage c) {
            onCombatStart(c);
        } else if (message instanceof GameSessionCancelledMessage && opponentId != null) {
            handleGameSessionCancelled();
        }
    }

    /**
     * Handles session cancellation by the opponent.
     */
    private void handleGameSessionCancelled() {
        if(!metaController.isNetworkCombat()){
            PopupUtils.showInfo("Session annulée", "Partie annulée",
                    "Votre adversaire a quitté la préparation du combat.");}

        Platform.runLater(metaController::handleSessionCancelled);
    }

    /**
     * Informs the opponent if the local player disconnects during the preparation phase.
     */
    public void handleDisconnection() {
        if (networkService.isConnected() && opponentId != null) {
            networkService.sendMessage(new GameSessionCancelledMessage(opponentId,networkService.getLocalPlayerId()));
        }
    }

    @Override
    public void onDisconnected() {
        /* Handled elsewhere */
    }
}