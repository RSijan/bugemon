package ulb.controllers;

import com.google.inject.Inject;
import ulb.PlayerState;
import ulb.network.messages.lobby.HostRequestMessage;
import ulb.network.messages.lobby.JoinRequestMessage;
import ulb.network.server.Server;
import ulb.network.service.NetworkService;
import ulb.utils.Log;
import ulb.utils.PopupUtils;
import ulb.views.PlayOnlineScreenView;

import java.io.IOException;
import java.net.*;
import java.util.Enumeration;

/**
 * Controller managing the online game selection screen.
 * Handles server initialization for hosts and connection logic for joining players.
 */
public class PlayOnlineScreenController extends Controller<PlayOnlineScreenView>
        implements PlayOnlineScreenView.Listener {

    private static final Log LOG = new Log(PlayOnlineScreenController.class);

    private Server server;
    private int serverPort;
    private final PlayerState playerState;
    private final NetworkService networkService;

    @Inject
    public PlayOnlineScreenController(final IMetaController metaController, PlayerState playerState, NetworkService networkService)
            throws IOException {

        super(metaController, new PlayOnlineScreenView());
        this.networkService = networkService;
        this.view.setListener(this);
        this.playerState = playerState;
        this.server = null;
        this.serverPort = -1;
    }

    /**
     * Handles the hosting logic:
     * starts a local server on a free port
     * and connects the host client to it.
     */
    @Override
    public void showLobbyScreen() {
        try {

            this.server = new Server();

            Thread serverThread = new Thread(() -> {
                try {
                    server.start(0); // 0 = automatic free port
                } catch (Exception e) {
                    LOG.error("Failed to start server", e);
                }
            });

            serverThread.setDaemon(true);
            serverThread.start();

            /*
             * Small delay to ensure the server has enough time
             * to initialize its ServerSocket.
             */
            Thread.sleep(100);

            this.serverPort = server.getPort();

            String localIp = getLocalIPAddress();

            LOG.log("Server started on " + localIp + ":" + serverPort);

            /*
             * Host connects to its own server
             */
            networkService.connect(localIp, serverPort);

            String playerId = playerState.getPlayerId();
            String displayName = view.getUsername();

            playerState.setDisplayName(displayName);

            networkService.setLocalPlayerId(playerId);

            this.metaController.lobbyScreen(localIp, serverPort);

            HostRequestMessage msg =
                    new HostRequestMessage(playerId, displayName);

            networkService.sendMessage(msg);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.warn("Server startup interrupted: " + e.getMessage());
        } catch (Exception e) {
            LOG.error("Failed to start server or connect", e);
        }
    }

    @Override
    public void joinGame(String ip, int port) {
        onJoinGame(ip, port);
    }

    /**
     * Connects to a remote host using a specified IP address.
     *
     * @param ip the host IP address
     * @param port the host port
     */
    public void onJoinGame(String ip, int port) {

        if (ip == null || ip.isBlank()) {
            LOG.warn("Cannot join game — IP address is null or blank.");
            return;
        }

        if (port <= 0 || port > 65535) {
            LOG.warn("Invalid port: " + port);
            return;
        }

        try {

            networkService.connect(ip, port);

            this.metaController.lobbyScreen(ip, port);
            String playerId = playerState.getPlayerId();
            String displayName = view.getUsername();
            playerState.setDisplayName(displayName);
            JoinRequestMessage msg =
                    new JoinRequestMessage(playerId, displayName);

            networkService.sendMessage(msg);

        }  catch (IOException e) {
            LOG.warn("Unable to connect to lobby: " + e.getMessage());
            PopupUtils.showError("Connexion impossible", "Adresse invalide");
        }

        catch (Exception e) {
            LOG.error("Failed to connect to remote host", e);
        }
    }

    /**
     * Returns the local IPv4 address of the machine.
     *
     * @return the local IP address
     */
    private String getLocalIPAddress() {

        try {

            Enumeration<NetworkInterface> interfaces =
                    NetworkInterface.getNetworkInterfaces();

            while (interfaces.hasMoreElements()) {

                NetworkInterface networkInterface =
                        interfaces.nextElement();

                if (!networkInterface.isUp()
                        || networkInterface.isLoopback()) {

                    continue;
                }

                Enumeration<InetAddress> addresses =
                        networkInterface.getInetAddresses();

                while (addresses.hasMoreElements()) {

                    InetAddress address = addresses.nextElement();

                    if (address instanceof Inet4Address
                            && !address.isLoopbackAddress()) {

                        return address.getHostAddress();
                    }
                }
            }

        } catch (SocketException e) {

            LOG.error("Failed to retrieve local IP address", e);
        }

        return "127.0.0.1";
    }

    /**
     * Returns to the main title screen.
     */
    @Override
    public void showTitleScreen() {
        this.metaController.returnTitleScreen();
    }
}