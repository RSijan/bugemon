package ulb.views;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import ulb.config.Config;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class HostGameView extends View implements Initializable {

    private HostGameView.Listener listener;

    @FXML
    private Button startButton;

    @FXML
    private Button backButton;

    public HostGameView() throws IOException {
        super(Config.HOST_GAME_FXML_PATH);
        this.listener = null;
        backButton.setOnAction(e -> listener.showPlayOnlineScreen());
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
    public void setListener(HostGameView.Listener listener) {
        this.listener = listener;
    }

    public interface Listener {
        void showPlayOnlineScreen();
    }
}
