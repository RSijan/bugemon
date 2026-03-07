package ulb.views;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ChoiceBox;
import ulb.PlayerState;
import ulb.controllers.BugemonRewardScreenController;
import ulb.models.Bugemon;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import static ulb.config.Config.BUGEMON_REWARD_SCREEN_FXML_PATH;

public class BugemonRewardScreenView extends View implements Initializable {
    private BugemonRewardScreenController controller;
    @FXML
    private ChoiceBox<Bugemon> choiceBox;

    public BugemonRewardScreenView() throws IOException {
        super(BUGEMON_REWARD_SCREEN_FXML_PATH);
        this.controller = null;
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
    }


    @Override
    protected String getTitle() {
        return "Choisissez un Bugémon auquel attribuer la récompense.";
    }
}
