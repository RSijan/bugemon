package ulb.controllers;

import com.google.inject.Inject;
import ulb.network.messages.lobby.HostRequestMessage;
import ulb.network.messages.lobby.JoinRequestMessage;
import ulb.network.service.NetworkService;
import ulb.views.PlayOnlineScreenView;

import java.io.IOException;

public class PlayOnlineScreenController extends Controller<PlayOnlineScreenView> implements PlayOnlineScreenView.Listener {

    private static final int SERVER_PORT = 8080;

    @Inject
    public PlayOnlineScreenController(final IMetaController metaController) throws IOException{
        super(metaController, new PlayOnlineScreenView());
        this.view.setListener(this);
    }

    @Override
    public void showLobbyScreen() {
        try {
            ulb.network.server.Server server = new ulb.network.server.Server();
            Thread serverThread = new Thread(() -> server.start(SERVER_PORT));
            serverThread.setDaemon(true);
            serverThread.start();

            Thread.sleep(100);

            NetworkService.getInstance().connect("127.0.0.1", SERVER_PORT);

            this.metaController.lobbyScreen();

            //TODO : corriger ajt playerID et hostID
            HostRequestMessage msg = new HostRequestMessage("Hote_" + (int)(Math.random()*100));
            NetworkService.getInstance().sendMessage(msg);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void onJoinGame(String ip) {
        NetworkService.getInstance().connect(ip, SERVER_PORT);

        this.metaController.lobbyScreen();

        JoinRequestMessage msg = new JoinRequestMessage("Joueur_", "0");
        NetworkService.getInstance().sendMessage(msg);
    }

    public void showTitleScreen() {
        this.metaController.returnTitleScreen();
    }
}