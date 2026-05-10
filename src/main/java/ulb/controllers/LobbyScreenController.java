package ulb.controllers;

import com.google.inject.Inject;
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

    @Inject
    public LobbyScreenController(final IMetaController metaController) throws IOException {
        super(metaController, new LobbyScreenView());
        this.view.setListener(this);

        // Register this controller to listen for incoming network messages
        NetworkService.getInstance().addObserver(this);
    }

    /**
     * Callback triggered when a new network message is received.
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
            LOG.log("Lobby updated -> players: " + syncMsg.getLobbyPlayerIDs());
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