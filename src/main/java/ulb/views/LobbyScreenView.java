package ulb.views;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import ulb.config.Config;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LobbyScreenView extends View implements Initializable {

    private LobbyScreenView.Listener listener;

    @FXML
    private Button joinButton;

    @FXML
    private Button backButton;

    public LobbyScreenView() throws IOException {
        super(Config.LOBBY_FXML_PATH);
        this.listener = null;
        backButton.setOnAction(e -> listener.showPlayOnlineScreen());
        //joinButton.setOnAction(e -> ); TODO join game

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
        this.listener = listener;
    }

    public interface Listener {
        void showPlayOnlineScreen();
    }
}
