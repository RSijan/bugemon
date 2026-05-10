package ulb.controllers;

import com.google.inject.Inject;
import javafx.application.Platform;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.lobby.SyncLobbyMessage;
import ulb.network.service.NetworkService;
import ulb.network.ClientNetworkListener;
import ulb.utils.Log;
import ulb.views.LobbyScreenView;

import java.io.IOException;

public class LobbyScreenController extends Controller<LobbyScreenView>
        implements LobbyScreenView.Listener, ClientNetworkListener {

    private static final Log LOG = new Log(LobbyScreenController.class);
    private final ulb.PlayerState playerState;

    @Inject
    public LobbyScreenController(final IMetaController metaController, ulb.PlayerState playerState) throws IOException {
        super(metaController, new LobbyScreenView());
        this.playerState = playerState;
        this.view.setListener(this);

        NetworkService.getInstance().addObserver(this);
    }

    @Override
    public void onMessageReceived(NetworkMessage message) {
        if (message == null) {
            LOG.warn("Received null message, ignoring.");
            return;
        }
        if (message instanceof SyncLobbyMessage syncMsg) {
            LOG.log("Lobby updated -> players: " + syncMsg.getLobbyPlayerIDs());
            // TODO: This is a temporary shortcut for testing. In a real implementation, we would wait for the host to start the game.
            if (syncMsg.getLobbyPlayerIDs().size() == 2) {
                LOG.log("2 players detected in lobby. Starting team selection immediately for testing.");
                String localId = playerState.getPlayerId();
                String opponentId = syncMsg.getLobbyPlayerIDs().stream()
                        .filter(id -> !id.equals(localId))
                        .findFirst()
                        .orElse(null);
                
                Platform.runLater(() -> this.metaController.onlineTeamSelection(opponentId));
            }
        }
    }

    public void showPlayOnlineScreen() {
        this.metaController.playOnline();
    }
}