package ulb.controllers;

import com.google.inject.Inject;
import javafx.application.Platform;
import ulb.PlayerState;
import ulb.models.team.Team;
import ulb.PlayerState;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.challenges.SendChallengeMessage;
import ulb.network.messages.challenges.AcceptChallengeMessage;
import ulb.network.messages.challenges.DeclineChallengeMessage;
import ulb.network.messages.dto.BugemonDTO;
import ulb.network.messages.lobby.HostLeftMessage;
import ulb.network.messages.lobby.SyncLobbyMessage;
import ulb.network.service.NetworkService;
import ulb.network.ClientNetworkListener;
import ulb.services.network.ChallengeService;
import ulb.services.network.GameSessionService;
import ulb.services.network.TeamSelectionService;
import ulb.utils.Log;
import ulb.views.LobbyScreenView;
import java.io.IOException;
import java.util.List;

/**
 * Controller for the Lobby screen.
 * Handles network updates and user interactions within the lobby.
 */
public class LobbyScreenController extends Controller<LobbyScreenView>
        implements LobbyScreenView.Listener, ClientNetworkListener {

    private static final Log LOG = new Log(LobbyScreenController.class);
    private final PlayerState playerState;
    private final GameSessionService gameSessionService;
    private final ChallengeService challengeService;
    private final TeamSelectionService teamSelectionService;

    @Inject
    public LobbyScreenController(final IMetaController metaController,
                                 PlayerState playerState,
                                 GameSessionService gameSessionService,
                                 ChallengeService challengeService,
                                 TeamSelectionService teamSelectionService) throws IOException {
        super(metaController, new LobbyScreenView());

        this.view.setListener(this);
        this.playerState = playerState;
        this.gameSessionService = gameSessionService;
        this.challengeService = challengeService;
        this.teamSelectionService = teamSelectionService;

        // Register this controller to listen for incoming network messages
        NetworkService.getInstance().addObserver(this);
    }

    /**
     * Updates the displayed lobby connection address.
     *
     * @param ip the host IP address
     * @param port the host port
     */
    public void setLobbyAddress(String ip, int port) {

        view.setLobbyAddress(ip, port);
    }

    /**
     * Callback triggered when a new network message is received.
     *
     * @param message The received network message.
     */
    @Override
    public void onMessageReceived(NetworkMessage message) {

        if (message == null) {
            LOG.warn("Received null message, ignoring.");
            return;
        }

        // Handle lobby synchronization messages
        if (message instanceof SyncLobbyMessage syncMsg) {

            String localPlayerId =
                    playerState.getPlayerId();

            LOG.log(
                    "Lobby updated -> players: "
                            + syncMsg.getLobbyPlayers()
            );
            view.updatePlayersList(
                    syncMsg.getLobbyPlayers(),
                    localPlayerId
            );
        }
        // Handle host disconnection
        if (message instanceof HostLeftMessage) {
            LOG.log("Host left the lobby.");
            view.showDisconnectedAlert();
            this.metaController.playOnline();
        } else if (message instanceof SendChallengeMessage challengeMsg) {
            handleIncomingChallenge(challengeMsg);
        } else if (message instanceof AcceptChallengeMessage acceptMsg) {
            handleChallengeAccepted(acceptMsg);
        } else if (message instanceof DeclineChallengeMessage declineMsg) {
            handleChallengeDeclined(declineMsg);
        }
    }

    public void challengePlayer(String targetPlayerId, String teamName) {
        try {
            if (targetPlayerId == null || targetPlayerId.isBlank()) {
                LOG.warn("Target player ID is invalid");
                return;
            }

            Team playerTeam = playerState.getPlayerTeam();
            if (!teamSelectionService.isValidTeam(playerTeam)) {
                LOG.warn("Player team is invalid - must have 1-6 Bugemons");
                return;
            }

            List<BugemonDTO> teamDTOs = teamSelectionService.convertTeamToDTOs(playerTeam);
            SendChallengeMessage challengeMsg = new SendChallengeMessage(targetPlayerId, teamName, teamDTOs);

            gameSessionService.createSession(playerState.getPlayerId(), targetPlayerId);
            challengeService.addOutgoingChallenge(playerState.getPlayerId(), targetPlayerId, teamName);

            NetworkService.getInstance().sendMessage(challengeMsg);
            LOG.log("Challenge sent to " + targetPlayerId);
        } catch (Exception e) {
            LOG.error("Failed to send challenge: " + e.getMessage(), e);
        }
    }

    private void handleIncomingChallenge(SendChallengeMessage challengeMsg) {
        String challengerId = challengeMsg.getPlayerChallengedID();
        String myId = playerState.getPlayerId();
        LOG.log("Received challenge from " + challengerId);
        challengeService.addIncomingChallenge(challengerId, myId, challengeMsg.getTeamName());
        Platform.runLater(() ->
                view.showChallengePopup(challengerId, challengeMsg.getTeamName())
        );
    }

    public void acceptChallenge(String challengerId, String teamName) {
        try {
            Team playerTeam = playerState.getPlayerTeam();
            if (!teamSelectionService.isValidTeam(playerTeam)) {
                LOG.warn("Player team is invalid - must have 1-6 Bugemons");
                return;
            }

            List<BugemonDTO> teamDTOs = teamSelectionService.convertTeamToDTOs(playerTeam);
            AcceptChallengeMessage acceptMsg = new AcceptChallengeMessage(teamName, teamDTOs, challengerId);

            challengeService.removeIncomingChallenge(playerState.getPlayerId(), challengerId);

            NetworkService.getInstance().sendMessage(acceptMsg);
            LOG.log("Challenge accepted from " + challengerId);
        } catch (Exception e) {
            LOG.error("Failed to accept challenge: " + e.getMessage(), e);
        }
    }

    private void handleChallengeAccepted(AcceptChallengeMessage acceptMsg) {
        String challengerId = acceptMsg.getPlayerChallengingID();
        LOG.log("Challenge accepted by " + challengerId);
        challengeService.removeOutgoingChallenge(playerState.getPlayerId(), challengerId);
        Platform.runLater(() -> view.hideWaitingPopup());
    }

    public void declineChallenge(String challengerId) {
        try {
            DeclineChallengeMessage declineMsg = new DeclineChallengeMessage(challengerId);
            challengeService.removeIncomingChallenge(playerState.getPlayerId(), challengerId);

            NetworkService.getInstance().sendMessage(declineMsg);
            LOG.log("Challenge declined from " + challengerId);
        } catch (Exception e) {
            LOG.error("Failed to decline challenge: " + e.getMessage(), e);
        }
    }

    private void handleChallengeDeclined(DeclineChallengeMessage declineMsg) {
        String declinerId = declineMsg.getPlayerChallengingID();
        LOG.log("Challenge declined by " + declinerId);
        challengeService.removeOutgoingChallenge(playerState.getPlayerId(), declinerId);
        gameSessionService.findActiveSessionBetweenPlayers(playerState.getPlayerId(), declinerId)
                .ifPresent(s -> gameSessionService.removeSession(s.getSessionId()));
        Platform.runLater(() -> view.hideWaitingPopup());
    }

    public List<ChallengeService.PendingChallenge> getIncomingChallenges() {
        return challengeService.getIncomingChallenges(playerState.getPlayerId());
    }

    public List<ChallengeService.PendingChallenge> getOutgoingChallenges() {
        return challengeService.getOutgoingChallenges(playerState.getPlayerId());
    }

    /**
     * Navigates back to the online selection screen.
     */
    @Override
    public void showPlayOnlineScreen() {

        this.metaController.playOnline();
    }

    @Override
    public void onChallengePlayer(String targetPlayerId) {
        challengePlayer(targetPlayerId, playerState.getPlayerTeam().getName());
    }

    @Override
    public void onAcceptChallenge(String challengerId) {
        acceptChallenge(challengerId, playerState.getPlayerTeam().getName());
    }

    @Override
    public void onDeclineChallenge(String challengerId) {
        declineChallenge(challengerId);
    }

    @Override
    public void onDisconnected() {
        LOG.log("Disconnected");
        Platform.runLater(() -> {
            view.showDisconnectedAlert();
            metaController.returnTitleScreen();
        });
    }
}