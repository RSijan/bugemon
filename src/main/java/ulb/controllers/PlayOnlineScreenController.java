package ulb.controllers;

import com.google.inject.Inject;
import ulb.views.PlayOnlineScreenView;
import ulb.network.service.NetworkService;

import java.io.IOException;

public class PlayOnlineScreenController extends Controller<PlayOnlineScreenView> implements PlayOnlineScreenView.Listener {

    // TODO : a modifier ou enlever
    private static final String SERVER_IP = "127.0.0.1"; // 127.0.0.1 = Ton propre ordinateur (localhost)
    private static final int SERVER_PORT = 8080;

    @Inject
    public PlayOnlineScreenController(final IMetaController metaController) throws IOException{
        super(metaController, new PlayOnlineScreenView());
        this.view.setListener(this);
    }

    /**
     * Navigates back to the title screen and resets the form.
     */
    public void showTitleScreen() {
        this.metaController.returnTitleScreen();
    }
    public void showHostGameScreen() {
        try {

            ulb.network.server.Server server = new ulb.network.server.Server();

            Thread serverThread = new Thread(() -> {
                server.start(SERVER_PORT);
            }, "Server-Thread");

            serverThread.setDaemon(true);
            serverThread.start();

            Thread.sleep(100);

            // Se connecter sois meme
            ulb.network.service.NetworkService.getInstance().connect("127.0.0.1", 8080);

            ulb.network.messages.lobby.HostRequestMessage msg =
                    new ulb.network.messages.lobby.HostRequestMessage("MonPseudoHote");
            ulb.network.service.NetworkService.getInstance().sendMessage(msg);
            System.out.println("Connecté au serveur");

            // 5. CHANGER D'ÉCRAN
            this.metaController.hostGame();

        } catch (Exception e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
    public void showLobbyScreen() {// 1. On lance la connexion avant d'y aller
        System.out.println("Connexion au serveur pour rejoindre...");
        NetworkService.getInstance().connect(SERVER_IP, SERVER_PORT);
        System.out.println("Connecté au serveur ");


        // 2. On change d'écran
        this.metaController.lobbyScreen();}
}
