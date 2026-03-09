package ulb.views.reward;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import ulb.PlayerState;
import ulb.controllers.reward.BugemonRewardScreenController;
import ulb.models.bugemon.Bugemon;
import ulb.views.View;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import static ulb.config.Config.BUGEMON_REWARD_SCREEN_FXML_PATH;

public class BugemonRewardScreenView extends View implements Initializable {

    private BugemonRewardScreenController controller;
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
        this.controller = null;
        choiceBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            confirmButton.setDisable(newValue == null);
        });
        confirmButton.setOnAction(e -> {
            try {
                onConfirm();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
    }

    public BugemonRewardScreenView(String fxmlPath) throws IOException {
        super(fxmlPath);
    }

    public void setController(BugemonRewardScreenController controller) {
        this.controller = controller;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadData();
    }

    public void loadData() {
        choiceBox.getItems().clear();
        PlayerState.getInstance().getTeam().stream().forEach(x -> choiceBox.getItems().add(x));
        if (controller != null && controller.getReward() != null) {
            rewardNameText.setText(controller.getReward().getName());
            rewardDescText.setText(controller.getReward().getDesc());
        }
        confirmButton.setDisable(true);
    }

    private void onConfirm() throws Exception {
        Bugemon selectedBugemon = choiceBox.getSelectionModel().getSelectedItem();
        if (selectedBugemon != null && controller != null) {
            controller.onBugemonSelected(selectedBugemon);
        }
    }

    @Override
    protected String getTitle() {
        return "Choisissez un Bugémon auquel attribuer la récompense.";
    }
}
