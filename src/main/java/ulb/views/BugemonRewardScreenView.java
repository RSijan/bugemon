package ulb.views;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ChoiceBox;
import ulb.controllers.BugemonRewardScreenController;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import static ulb.config.Config.BUGEMON_REWARD_SCREEN_FXML_PATH;

public class BugemonRewardScreenView extends View implements Initializable {

    ObservableList list = FXCollections.observableArrayList();
    private BugemonRewardScreenController controller;
    @FXML
    private ChoiceBox<String> choiceBox;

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

    private void loadData() {
       //todo
    }


    @Override
    protected String getTitle() {
        return "Choisissez un Bugémon auquel attribuer la récompense.";
    }
}
