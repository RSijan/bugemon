package ulb.views.combat;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import ulb.controllers.combat.DefeatController;
import ulb.views.View;

import java.io.IOException;

import static ulb.config.Config.DEFEAT_SCREEN_FXML_PATH;

public class DefeatView extends View {

    private Listener listener;

    @FXML
    private Button continueButton;

    public interface Listener {

        void continueGame() throws Exception;
    }

    public DefeatView() throws IOException {
        super(DEFEAT_SCREEN_FXML_PATH);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
        this.continueButton.setOnAction(e -> {
            try {
                listener.continueGame();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
    }

    @Override
    protected String getTitle() {
        return "Defeat";
    }
}
