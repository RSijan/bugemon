package ulb.views;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import ulb.config.Config;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LobbyScreenView extends View implements Initializable {

    private LobbyScreenView.Listener listener;

    private static final String hostIPTest = "192.168.0.1"; //todo mettre la bonne ip
    @FXML
    private Label ipLabel;

    @FXML
    private Button startButton;

    @FXML
    private Button backButton;

    public LobbyScreenView() throws IOException {
        super(Config.LOBBY_SCREEN_FXML_PATH);
        this.listener = null;

        ipLabel.setText("IP de la partie : " + hostIPTest);
        backButton.setOnAction(e -> {
            if (listener != null) listener.showPlayOnlineScreen();
        });
//        startButton.setOnAction(e -> ); TODO start Game
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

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
    public void setListener(LobbyScreenView.Listener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null");
        }
        this.listener = listener;
    }

    public interface Listener {
        void showPlayOnlineScreen();
    }
}
