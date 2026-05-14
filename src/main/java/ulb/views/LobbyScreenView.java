package ulb.views;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import ulb.config.Config;

import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.ResourceBundle;

public class LobbyScreenView extends View implements Initializable {

    public interface Listener {
        void showPlayOnlineScreen();
        void onChallengePlayer(String targetPlayerId);
        void onAcceptChallenge(String challengerId);
        void onDeclineChallenge(String challengerId);
        void onCancelChallenge(String challengerId);
    }

    @FXML private Label  ipLabel;
    @FXML private Button backButton;
    @FXML private VBox   playersContainer;

    @FXML private StackPane challengePopupOverlay;
    @FXML private Label     popupChallengerLabel;
    @FXML private Label     popupTeamLabel;
    @FXML private Button    popupAcceptButton;
    @FXML private Button    popupDeclineButton;

    @FXML private StackPane waitingPopupOverlay;
    @FXML private Label     waitingLabel;
    @FXML private Button    waitingCancelButton;

    private Listener listener;
    private String currentChallengerId;

    public LobbyScreenView() throws IOException {
        super(Config.LOBBY_SCREEN_FXML_PATH);
        this.listener = null;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        backButton.setOnAction(e -> {
            if (listener != null) listener.showPlayOnlineScreen();
        });

        popupAcceptButton.setOnAction(e -> {
            if (listener != null && currentChallengerId != null) {
                listener.onAcceptChallenge(currentChallengerId);
            }
            hideChallengePopup();
        });

        popupDeclineButton.setOnAction(e -> {
            if (listener != null && currentChallengerId != null) {
                listener.onDeclineChallenge(currentChallengerId);
            }
            hideChallengePopup();
        });

        waitingCancelButton.setOnAction(e -> {
            if (listener != null && currentChallengerId != null) {
                listener.onCancelChallenge(currentChallengerId);
            }
            hideWaitingPopup();
        });

        hideChallengePopup();
        hideWaitingPopup();
    }

    @Override
    protected String getTitle() { return ""; }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    public void setListener(Listener listener) {
        if (listener == null) throw new IllegalArgumentException("Listener cannot be null");
        this.listener = listener;
    }

    public void setLobbyAddress(String ip, int port) {
        ipLabel.setText("Adresse de la partie : " + ip + "\nPort : " + port);
    }

    /**
     * Rebuilds the player list from a Map<playerId, displayName>.
     * Shows a "Defier" button next to each player except the local player.
     */
    public void updatePlayersList(Map<String, String> lobbyPlayers, String localPlayerId) {
        playersContainer.getChildren().clear();

        for (Map.Entry<String, String> entry : lobbyPlayers.entrySet()) {
            String playerId   = entry.getKey();
            String displayName = entry.getValue();

            HBox row = new HBox(10);
            row.setStyle("-fx-alignment: CENTER_LEFT; -fx-padding: 4 8 4 8;");

            String displayText = playerId.equals(localPlayerId)
                    ? displayName + " (vous)"
                    : displayName;

            Label nameLabel = new Label(displayText);
            nameLabel.setPrefWidth(230);
            nameLabel.setStyle("-fx-font-size: 14px;");
            row.getChildren().add(nameLabel);

            if (!playerId.equals(localPlayerId)) {
                Button challengeBtn = new Button("Defier");
                challengeBtn.setPrefWidth(100);
                challengeBtn.setOnAction(e -> {
                    if (listener != null) listener.onChallengePlayer(playerId);
                    currentChallengerId = playerId;
                    showWaitingPopup(displayName);
                });
                row.getChildren().add(challengeBtn);
            }

            playersContainer.getChildren().add(row);
        }
    }

    // -------------------------------------------------------------------------
    // Popup API — called by LobbyScreenController via Platform.runLater()
    // -------------------------------------------------------------------------

    public void showChallengePopup(String challengerId, String challengerDisplayName) {
        currentChallengerId = challengerId;
        popupChallengerLabel.setText(challengerDisplayName + " veut vous defier !");
        popupTeamLabel.setVisible(false); // Hide the team label since team selection happens later
        challengePopupOverlay.setVisible(true);
        challengePopupOverlay.setManaged(true);
    }

    public void hideChallengePopup() {
        challengePopupOverlay.setVisible(false);
        challengePopupOverlay.setManaged(false);
        currentChallengerId = null;
    }

    public void showWaitingPopup(String targetPlayerName) {
        waitingLabel.setText("En attente de la reponse de " + targetPlayerName + "...");
        waitingPopupOverlay.setVisible(true);
        waitingPopupOverlay.setManaged(true);
    }

    public void hideWaitingPopup() {
        waitingPopupOverlay.setVisible(false);
        waitingPopupOverlay.setManaged(false);
    }
}