package ulb.views.reward;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import ulb.controllers.reward.ReplaceAttackScreenController;
import ulb.models.attack.Attack;
import ulb.views.View;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import static ulb.config.Config.REPLACE_ATTACK_SCREEN_FXML_PATH;

public class ReplaceAttackScreenView extends View implements Initializable {

    @FXML
    private Button replaceButton;

    @FXML
    private ChoiceBox<Attack> attackChoiceBox;

    @FXML
    private Label attackToReplaceLabel;

    private ReplaceAttackScreenController controller;

    public ReplaceAttackScreenView() throws IOException {
        super(REPLACE_ATTACK_SCREEN_FXML_PATH);
        this.controller = null;
        replaceButton.setOnAction(e -> {
            Attack selectedAttack = attackChoiceBox.getSelectionModel().getSelectedItem();
            if (selectedAttack != null && controller != null) {
                try {
                    controller.onReplace(selectedAttack);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }
        });
    }

    public ReplaceAttackScreenView(String fxmlPath) throws IOException {
        super(fxmlPath);
    }

    public void setController(ReplaceAttackScreenController controller) {
        this.controller = controller;
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        attackChoiceBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            replaceButton.setDisable(newValue == null);
        });
    }

    public void loadData() {
        attackChoiceBox.getItems().clear();
        if (controller != null && controller.getTargetedBugemon() != null) {
            attackChoiceBox.getItems().addAll(controller.getTargetedBugemon().getMoveSet());
        }
    }

    @Override
    protected String getTitle() {
        return "Choisissez une attaque à remplacer.";
    }
}
