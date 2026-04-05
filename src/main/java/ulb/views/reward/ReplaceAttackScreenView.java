package ulb.views.reward;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import ulb.controllers.reward.ReplaceAttackScreenController;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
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

    private Listener listener;

    public interface Listener {

        void onReplace(Attack selectedAttack) throws Exception;

        Bugemon getTargetedBugemon();
    }

    public ReplaceAttackScreenView() throws IOException {
        super(REPLACE_ATTACK_SCREEN_FXML_PATH);
        this.listener = null;
        replaceButton.setOnAction(e -> {
            Attack selectedAttack = attackChoiceBox.getSelectionModel().getSelectedItem();
            if (selectedAttack != null && listener != null) {
                try {
                    listener.onReplace(selectedAttack);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }
        });
    }

    public ReplaceAttackScreenView(String fxmlPath) throws IOException {
        super(fxmlPath);
    }

    public void setListener(ReplaceAttackScreenController listener) {
        this.listener = listener;
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        attackChoiceBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            replaceButton.setDisable(newValue == null);
        });
    }

    public void loadData() {
        attackChoiceBox.getItems().clear();
        if (listener != null && listener.getTargetedBugemon() != null) {
            attackChoiceBox.getItems().addAll(listener.getTargetedBugemon().getMoveSet());
        }
    }

    @Override
    protected String getTitle() {
        return "Choisissez une attaque à remplacer.";
    }
}
