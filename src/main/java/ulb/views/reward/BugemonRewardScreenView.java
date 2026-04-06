package ulb.views.reward;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import ulb.models.TargetedReward;
import ulb.models.bugemon.Bugemon;
import ulb.views.View;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.stream.Stream;
import static ulb.config.Config.BUGEMON_REWARD_SCREEN_FXML_PATH;

public class BugemonRewardScreenView extends View implements Initializable {

    private Listener listener;

    @FXML
    private ChoiceBox<Bugemon> choiceBox;

    @FXML
    private Label rewardNameText;

    @FXML
    private Label rewardDescText;

    @FXML
    private Button confirmButton;

    public BugemonRewardScreenView() throws IOException {
        super(BUGEMON_REWARD_SCREEN_FXML_PATH);
        this.listener = null;
        choiceBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> confirmButton.setDisable(newValue == null));
        confirmButton.setOnAction(e -> {
            try {
                onConfirm();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
    }

    public void loadData() {
        choiceBox.getItems().clear();
        if (listener == null) {
            confirmButton.setDisable(true);
            return;
        }
        listener.getBugemons().forEach(x -> choiceBox.getItems().add(x));
        if (listener.getReward() != null) {
            rewardNameText.setText(listener.getRewardName());
            rewardDescText.setText(listener.getRewardDesc());
        }
        confirmButton.setDisable(true);
    }

    private void onConfirm() throws Exception {
        Bugemon selectedBugemon = choiceBox.getSelectionModel().getSelectedItem();
        if (selectedBugemon != null && listener != null) {
            listener.onBugemonSelected(selectedBugemon);
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    @Override
    protected String getTitle() {
        return "Choisissez un Bugémon auquel attribuer la récompense.";
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public interface Listener {

        Stream<Bugemon> getBugemons();
        TargetedReward getReward();
        void onBugemonSelected(Bugemon bugemon) throws Exception;
        String getRewardName();
        String getRewardDesc();
    }
}
