package ulb.controllers;

import com.google.inject.Inject;
import ulb.PlayerState;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.challenges.SendCancelledChallengeMessage;
import ulb.network.messages.challenges.SendChallengeMessage;
import ulb.network.messages.challenges.AcceptChallengeMessage;
import ulb.network.messages.challenges.DeclineChallengeMessage;
import ulb.network.messages.lobby.HostLeftMessage;
import ulb.network.messages.lobby.LeaveLobbyMessage;
import ulb.network.messages.lobby.SyncLobbyMessage;
import ulb.network.messages.match.GameSessionCancelledMessage;
import ulb.network.service.NetworkService;
import ulb.network.ClientNetworkListener;
import ulb.services.network.ChallengeService;
import ulb.services.network.GameSessionService;
import ulb.utils.Log;
import ulb.utils.PopupUtils;
import ulb.views.LobbyScreenView;

import javafx.application.Platform;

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
    private final NetworkService networkService;

    @Inject
    public LobbyScreenController(final IMetaController metaController,
            PlayerState playerState,
            GameSessionService gameSessionService,
            ChallengeService challengeService,
            NetworkService networkService) throws IOException {
        super(metaController, new LobbyScreenView());

        this.view.setListener(this);
        this.playerState = playerState;
        this.gameSessionService = gameSessionService;
        this.challengeService = challengeService;

        // Register this controller to listen for incoming network messages
        this.networkService = networkService;
        networkService.addObserver(this);
    }

    /**
     * Updates the displayed lobby connection address.
     *
     * @param ip   the host IP address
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

            String localPlayerId = playerState.getPlayerId();

            LOG.log(
                    "Lobby updated -> players: "
                            + syncMsg.getLobbyPlayers());
            view.updatePlayersList(
                    syncMsg.getLobbyPlayers(),
                    localPlayerId);
        }
        if (message instanceof HostLeftMessage) {
            LOG.log("Host left the lobby.");
        } else if (message instanceof SendChallengeMessage challengeMsg) {
            handleIncomingChallenge(challengeMsg);
        } else if (message instanceof AcceptChallengeMessage acceptMsg) {
            handleChallengeAccepted(acceptMsg);
        } else if (message instanceof DeclineChallengeMessage declineMsg) {
            handleChallengeDeclined(declineMsg);
        } else if (message instanceof SendCancelledChallengeMessage cancelledMsg) {
            handleChallengeCancelled(cancelledMsg);
        }
    }

    public void challengePlayer(String targetPlayerId) {
        try {
            if (targetPlayerId == null || targetPlayerId.isBlank()) {
                LOG.warn("Target player ID is invalid");
                return;
            }

            SendChallengeMessage challengeMsg = new SendChallengeMessage(targetPlayerId, playerState.getPlayerId(), playerState.getDisplayName());

            gameSessionService.createSession(playerState.getPlayerId(), targetPlayerId);
            challengeService.addOutgoingChallenge(playerState.getPlayerId(), targetPlayerId);

            networkService.sendMessage(challengeMsg);
            LOG.log("Challenge sent to " + targetPlayerId);
        } catch (Exception e) {
            LOG.error("Failed to send challenge: " + e.getMessage(), e);
        }
    }

    private void handleIncomingChallenge(SendChallengeMessage challengeMsg) {
        String challengerId = challengeMsg.getPlayerChallengingID();
        String myId = playerState.getPlayerId();
        LOG.log("Received challenge from " + challengerId);
        challengeService.addIncomingChallenge(challengerId, myId);
        Platform.runLater(() -> view.showChallengePopup(challengerId, challengeMsg.getPlayerChallengingName()));
    }

    public void acceptChallenge(String challengerId) {
        try {
            AcceptChallengeMessage acceptMsg = new AcceptChallengeMessage(challengerId, playerState.getPlayerId());

            challengeService.removeIncomingChallenge(playerState.getPlayerId(), challengerId);

            networkService.sendMessage(acceptMsg);
            LOG.log("Challenge accepted from " + challengerId);

            Platform.runLater(() -> {
                view.hideWaitingPopup();
                metaController.onlineTeamSelection(challengerId);
            });
        } catch (Exception e) {
            LOG.error("Failed to accept challenge: " + e.getMessage(), e);
        }
    }

    private void handleChallengeAccepted(AcceptChallengeMessage acceptMsg) {
        String acceptorId = acceptMsg.getPlayerAcceptingID();
        LOG.log("Challenge accepted by " + acceptorId);
        PopupUtils.showInfo("Défi accepté","Votre défi a été accepté","Préparation du combat...");
        challengeService.removeOutgoingChallenge(playerState.getPlayerId(), acceptorId);
        Platform.runLater(() -> {
            view.hideWaitingPopup();
            metaController.onlineTeamSelection(acceptorId);
        });
    }

    public void declineChallenge(String challengerId) {
        try {
            DeclineChallengeMessage declineMsg = new DeclineChallengeMessage(challengerId);
            challengeService.removeIncomingChallenge(playerState.getPlayerId(), challengerId);

            networkService.sendMessage(declineMsg);
            LOG.log("Challenge declined from " + challengerId);
        } catch (Exception e) {
            LOG.error("Failed to decline challenge: " + e.getMessage(), e);
        }
    }

    private void handleChallengeDeclined(DeclineChallengeMessage declineMsg) {
        String declinerId = declineMsg.getPlayerChallengingID();
        LOG.log("Challenge declined by " + declinerId);
        PopupUtils.showInfo("Défi refusé", "Votre défi a été refusé",
                "Le joueur a refusé votre invitation.");
        challengeService.removeOutgoingChallenge(playerState.getPlayerId(), declinerId);
        gameSessionService.findActiveSessionBetweenPlayers(playerState.getPlayerId(), declinerId)
                .ifPresent(s -> gameSessionService.removeSession(s.getSessionId()));
        Platform.runLater(view::hideWaitingPopup);
    }

    private void handleChallengeCancelled(SendCancelledChallengeMessage cancelMsg) {
        String cancellingPlayerId = cancelMsg.getPlayerChallengingID();
        LOG.log("Challenge cancelled by " + cancellingPlayerId);
        PopupUtils.showInfo("Défi annulé", "Invitation annulée", "Le joueur a annulé sa demande.");
        challengeService.removeIncomingChallenge(cancellingPlayerId, playerState.getPlayerId());

        gameSessionService.findActiveSessionBetweenPlayers(playerState.getPlayerId(), cancellingPlayerId)
                .ifPresent(session -> gameSessionService.removeSession(session.getSessionId()));

        Platform.runLater(view::hideChallengePopup);
    }

    public List<ChallengeService.PendingChallenge> getIncomingChallenges() {
        return challengeService.getIncomingChallenges(playerState.getPlayerId());
    }

    public List<ChallengeService.PendingChallenge> getOutgoingChallenges() {
        return challengeService.getOutgoingChallenges(playerState.getPlayerId());
    }

    public void onCancelChallenge(String targetPlayerId) {
        try {
            if (targetPlayerId == null || targetPlayerId.isBlank()) {
                LOG.warn("Target player ID is invalid");
                return;
            }
            SendCancelledChallengeMessage cancelMsg =
                    new SendCancelledChallengeMessage(targetPlayerId,playerState.getPlayerId());

            challengeService.removeOutgoingChallenge(playerState.getPlayerId(),targetPlayerId);

            gameSessionService.findActiveSessionBetweenPlayers(playerState.getPlayerId(),targetPlayerId)
                    .ifPresent(session -> gameSessionService.removeSession(session.getSessionId()));

            networkService.sendMessage(cancelMsg);
            LOG.log("Challenge cancelled for "+ targetPlayerId);

        } catch (Exception e) {
            LOG.error("Failed to cancel challenge: "+ e.getMessage(),e);
        }
    }

    /**
     * Leaves the current lobby and returns
     * to the online selection screen.
     */
    @Override
    public void showPlayOnlineScreen() {
        String playerId = playerState.getPlayerId();
        LeaveLobbyMessage msg = new LeaveLobbyMessage(playerId);

        networkService.sendMessage(msg);
        this.metaController.playOnline();
    }

    @Override
    public void onChallengePlayer(String targetPlayerId) {
        challengePlayer(targetPlayerId);
    }

    @Override
    public void onAcceptChallenge(String challengerId) {
        acceptChallenge(challengerId);
    }

    @Override
    public void onDeclineChallenge(String challengerId) {
        declineChallenge(challengerId);
    }

    @Override
    public void onDisconnected() {
        /* Handled elsewhere */
    }

    /**
     * Cancels all outgoing challenges sent by the current player.
     */
    private void cancelAllOutgoingChallenges() {
        String playerId = playerState.getPlayerId();
        challengeService.getOutgoingChallenges(playerId).forEach(
                challenge -> onCancelChallenge(challenge.getChallengedId()));
    }

    /**
     * Declines all incoming challenges received by the current player.
     */
    private void declineAllIncomingChallenges() {
        String playerId = playerState.getPlayerId();
        challengeService.getIncomingChallenges(playerId).forEach(
                challenge -> declineChallenge(challenge.getChallengerId()));
    }

    /**
     * Cancels all active game sessions involving the current player.
     *
     * <p>
     * Iterates through all sessions associated with the current player
     * and sends a {@link GameSessionCancelledMessage} to the opponent
     * of each session.
     * </p>
     *
     * <p>
     * This is typically used when the player closes the application
     * or disconnects unexpectedly while participating in an online flow
     * such as team selection.
     * </p>
     */
    private void cancelAllActiveSessions() {
        String playerId = playerState.getPlayerId();
        gameSessionService.getPlayerSessions(playerId).forEach(
                session -> {String otherPlayer = session.getPlayer1Id().equals(playerId)
                                    ? session.getPlayer2Id()
                                    : session.getPlayer1Id();

                    networkService.sendMessage(new GameSessionCancelledMessage(otherPlayer,playerId));
                });
    }

    public void handleDisconnection() {
        if (networkService.isConnected()) {
            cancelAllActiveSessions();
            cancelAllOutgoingChallenges();
            declineAllIncomingChallenges();
            String playerId = playerState.getPlayerId();
            LeaveLobbyMessage msg = new LeaveLobbyMessage(playerId);
            networkService.sendMessage(msg);
        }
    }
}