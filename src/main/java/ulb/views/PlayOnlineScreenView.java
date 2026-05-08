package ulb.views;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import ulb.config.Config;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class PlayOnlineScreenView extends View implements Initializable {

    private PlayOnlineScreenView.Listener listener;

    @FXML
    private Button hostGameButton;

    @FXML
    private Button joinGameButton;

    @FXML
    private Button backButton;

    public PlayOnlineScreenView() throws IOException {
        super(Config.PLAY_ONLINE_FXML_PATH);
        this.listener = null;
        this.hostGameButton.setOnAction(e -> listener.showHostGameScreen());
        this.joinGameButton.setOnAction(e -> listener.showLobbyScreen());
        this.backButton.setOnAction(e -> listener.showTitleScreen());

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
    public void setListener(PlayOnlineScreenView.Listener listener) {
        this.listener = listener;
    }

    public interface Listener {
        void showTitleScreen();
        void showHostGameScreen();
        void showLobbyScreen();
    }
}
