package ulb.controllers;

import com.google.inject.Inject;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.MessageType;
import ulb.network.messages.lobby.SyncLobbyMessage;
import ulb.network.service.NetworkService;
import ulb.network.ClientNetworkListener;
import ulb.utils.Log;
import ulb.views.LobbyScreenView;

import java.io.IOException;

public class LobbyScreenController extends Controller<LobbyScreenView>
        implements LobbyScreenView.Listener, ClientNetworkListener {

    private static final Log LOG = new Log(LobbyScreenController.class);

    @Inject
    public LobbyScreenController(final IMetaController metaController) throws IOException {
        super(metaController, new LobbyScreenView());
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
        }
    }

    public void showPlayOnlineScreen() {
        this.metaController.playOnline();
    }
}