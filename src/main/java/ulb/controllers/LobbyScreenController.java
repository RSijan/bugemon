package ulb.controllers;

import com.google.inject.Inject;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.MessageType;
import ulb.network.messages.lobby.SyncLobbyMessage;
import ulb.network.service.NetworkService;
import ulb.network.ClientNetworkListener;
import ulb.views.LobbyScreenView;

import java.io.IOException;

public class LobbyScreenController extends Controller<LobbyScreenView>
        implements LobbyScreenView.Listener, ClientNetworkListener {

    @Inject
    public LobbyScreenController(final IMetaController metaController) throws IOException {
        super(metaController, new LobbyScreenView());
        this.view.setListener(this);

        NetworkService.getInstance().addObserver(this);
    }

    @Override
    public void onMessageReceived(NetworkMessage message) {
        if (message instanceof SyncLobbyMessage syncMsg) {
            System.out.println("Mise à jour reçue ! Joueurs : " + syncMsg.getLobbyPlayerIDs());
        }
    }

    public void showPlayOnlineScreen() {
        this.metaController.playOnline();
    }
}