package ulb.views;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import ulb.config.Config;
import ulb.network.service.NetworkService;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class LobbyScreenView extends View implements Initializable {

    private LobbyScreenView.Listener listener;

    @FXML
    private Label ipLabel;

    @FXML
    private Button startButton;

    @FXML
    private Button backButton;

    @FXML
    private VBox playersContainer;

    public LobbyScreenView() throws IOException {

        super(Config.LOBBY_SCREEN_FXML_PATH);

        this.listener = null;

        backButton.setOnAction(e -> {

            if (listener != null) {
                listener.showPlayOnlineScreen();
            }
        });

        // startButton.setOnAction(e -> ); TODO start Game
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    /**
     * Displays the lobby connection address.
     *
     * @param ip the host IP address
     * @param port the host port
     */
    public void setLobbyAddress(String ip, int port) {

        ipLabel.setText(
                "Adresse de la partie : "
                        + ip
                        + ":"
                        + port
        );
    }

    @Override
    protected String getTitle() {
        return "";
    }

    /**
     * Sets the controller associated with this view.
     *
     * @param listener the controller listener
     */
    public void setListener(LobbyScreenView.Listener listener) {

        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null");
        }
        this.listener = listener;
    }

    /**
     * Displays all players currently in the lobby.
     *
     * @param lobbyPlayers the lobby players map
     * @param localPlayerId the local player ID
     */
    public void updatePlayersList(
            Map<String, String> lobbyPlayers,
            String localPlayerId
    ) {

        playersContainer.getChildren().clear();

        for (Map.Entry<String, String> entry
                : lobbyPlayers.entrySet()) {

            String playerId = entry.getKey();

            String displayName = entry.getValue();

            String displayText = displayName;

            if (playerId.equals(localPlayerId)) {
                displayText += " (vous)";
            }

            Button playerButton = new Button(displayText);

            playerButton.setPrefWidth(300);

            playersContainer.getChildren().add(playerButton);
        }
    }

    public interface Listener {
        void showPlayOnlineScreen();
    }
}
