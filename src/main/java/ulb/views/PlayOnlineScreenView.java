package ulb.views;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import ulb.config.Config;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class PlayOnlineScreenView extends View implements Initializable {

    private PlayOnlineScreenView.Listener listener;

    private static final String hostIPTest = "192.168.0.1";

    @FXML
    private Button hostGameButton;

    @FXML
    private TextField ipField;

    @FXML
    private Button joinGameButton;

    @FXML
    private Button backButton;

    public PlayOnlineScreenView() throws IOException {
        super(Config.PLAY_ONLINE_FXML_PATH);
        this.listener = null;
        this.hostGameButton.setOnAction(e -> {
            if (listener != null) listener.showLobbyScreen();
        });
        joinGameButton.setOnAction(e -> {
            if (listener != null && ipField.getText().equals(hostIPTest)) {
                listener.showLobbyScreen();
            }
        });
        this.backButton.setOnAction(e -> {
            if (listener != null) listener.showTitleScreen();
        });

    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        joinGameButton.setDisable(true);
        ipField.textProperty().addListener((observable, oldValue, newValue) -> {
            boolean validIp = newValue.equals(hostIPTest);
            joinGameButton.setDisable(!validIp);
        });
    }

    @Override
    protected String getTitle() {
        return "";
    }

    /**
     * Sets the controller associated with this view.
     *
     * @param listener the AddBugemonScreenController instance
     */
    public void setListener(PlayOnlineScreenView.Listener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null");
        }
        this.listener = listener;
    }

    public interface Listener {
        void showTitleScreen();

        void showLobbyScreen();
    }
}
