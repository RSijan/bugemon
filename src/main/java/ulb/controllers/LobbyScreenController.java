package ulb.controllers;

import com.google.inject.Inject;
import ulb.PlayerState;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.lobby.SyncLobbyMessage;
import ulb.network.service.NetworkService;
import ulb.network.ClientNetworkListener;
import ulb.utils.Log;
import ulb.views.LobbyScreenView;

import java.io.IOException;

/**
 * Controller for the Lobby screen.
 * Handles network updates and user interactions within the lobby.
 */
public class LobbyScreenController extends Controller<LobbyScreenView>
        implements LobbyScreenView.Listener, ClientNetworkListener {

    private static final Log LOG = new Log(LobbyScreenController.class);
    private final PlayerState playerState;

    @Inject
    public LobbyScreenController(final IMetaController metaController, PlayerState playerState)
            throws IOException {

        super(metaController, new LobbyScreenView());

        this.view.setListener(this);
        this.playerState = playerState;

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
            String localPlayerId = playerState.getPlayerId();
            LOG.log("Lobby updated -> players: "
                    + syncMsg.getLobbyPlayerIDs());

            view.updatePlayersList(syncMsg.getLobbyPlayerIDs(), localPlayerId);
        }
    }

    /**
     * Navigates back to the online selection screen.
     */
    @Override
    public void showPlayOnlineScreen() {

        this.metaController.playOnline();
    }
}