package ulb.controllers;

import com.google.inject.Inject;
import ulb.network.messages.lobby.HostRequestMessage;
import ulb.network.messages.lobby.JoinRequestMessage;
import ulb.network.service.NetworkService;
import ulb.utils.Log;
import ulb.views.PlayOnlineScreenView;

import java.io.IOException;

/**
 * Controller managing the online game selection screen.
 * Handles server initialization for hosts and connection logic for joining players.
 */
public class PlayOnlineScreenController extends Controller<PlayOnlineScreenView> implements PlayOnlineScreenView.Listener {

    private static final int SERVER_PORT = 8080;
    private static final Log LOG = new Log(PlayOnlineScreenController.class);

    @Inject
    public PlayOnlineScreenController(final IMetaController metaController) throws IOException {
        super(metaController, new PlayOnlineScreenView());
        this.view.setListener(this);
    }

    /**
     * Handles the hosting logic: starts a local server and connects the client.
     * Triggered when the user chooses to host a game.
     */
    @Override
    public void showLobbyScreen() {
        try {
            // Initialize and start the game server in a separate thread to avoid UI freezing
            ulb.network.server.Server server = new ulb.network.server.Server();
            Thread serverThread = new Thread(() -> server.start(SERVER_PORT));

            // Mark thread as daemon so it terminates when the application closes
            serverThread.setDaemon(true);
            serverThread.start();

            Thread.sleep(100);

            // TODO: Dynamic IP management needed. Currently defaulting to localhost for the host.
            NetworkService.getInstance().connect("127.0.0.1", SERVER_PORT);

            this.metaController.lobbyScreen();

            // TODO: Replace random generation with actual player/host profile data
            HostRequestMessage msg = new HostRequestMessage("Hote_" + (int)(Math.random()*100));
            NetworkService.getInstance().sendMessage(msg);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.warn("Server startup interrupted: " + e.getMessage());
        } catch (Exception e) {
            LOG.error("Failed to start server or connect", e);
        }
    }

    /**
     * Connects to a remote host using a specified IP address.
     * @param ip The IP address of the host server.
     */
    public void onJoinGame(String ip) {
        // Validation check for the provided IP address
        if (ip == null || ip.isBlank()) {
            LOG.warn("Cannot join game — IP address is null or blank.");
            return;
        }

        NetworkService.getInstance().connect(ip, SERVER_PORT);

        this.metaController.lobbyScreen();

        JoinRequestMessage msg = new JoinRequestMessage("Joueur_", "0");
        NetworkService.getInstance().sendMessage(msg);
    }

    /**
     * Returns to the main title screen.
     */
    public void showTitleScreen() {
        this.metaController.returnTitleScreen();
    }
}