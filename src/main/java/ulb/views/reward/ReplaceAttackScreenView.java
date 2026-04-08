package ulb.views.reward;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.views.View;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import ulb.config.Config;

/**
 * View responsible for the screen where a player chooses an existing attack to be replaced.
 * <p>
 * This view is typically used when a Bugemon learns a new attack but already has a full
 * moveset. It provides a {@link ChoiceBox} to select the attack to discard.
 * </p>
 */
public class ReplaceAttackScreenView extends View implements Initializable {

    @FXML
    private Button replaceButton;

    @FXML
    private ChoiceBox<Attack> attackChoiceBox;

    private Listener listener;

    /**
     * Constructs the attack replacement view and initializes the button behavior.
     * <p>
     * The replace button triggers the {@code onReplace} callback of the listener
     * using the currently selected attack from the choice box.
     * </p>
     *
     * @throws IOException if the FXML resource for the replacement screen cannot be loaded.
     */
    public ReplaceAttackScreenView() throws IOException {
        super(Config.REPLACE_ATTACK_SCREEN_FXML_PATH);
        this.listener = null;
        replaceButton.setOnAction(e -> {
            final Attack selectedAttack = attackChoiceBox.getSelectionModel().getSelectedItem();
            if (selectedAttack != null && listener != null) {
                try {
                    listener.onReplace(selectedAttack);
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }
        });
    }

    /**
     * Populates the choice box with the current moveset of the targeted Bugemon.
     * <p>
     * Clears existing items first and only adds new ones if a valid listener
     * and Bugemon are available.
     * </p>
     */
    public void loadData() {
        attackChoiceBox.getItems().clear();
        if (listener != null && listener.getTargetedBugemon() != null) {
            attackChoiceBox.getItems().addAll(listener.getTargetedBugemon().getMoveSet());
        }
    }

    /**
     * Initializes the controller logic.
     * <p>
     * Adds a listener to the selection model to ensure the replacement button
     * is only enabled when an attack is actually selected.
     * </p>
     *
     * @param url            The location used to resolve relative paths for the root object.
     * @param resourceBundle The resources used to localize the root object.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        attackChoiceBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            replaceButton.setDisable(newValue == null);
        });
    }

    @Override
    protected String getTitle() {
        return "Choisissez une attaque à remplacer.";
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public interface Listener {

        /**
         * Triggered when the user confirms which attack they want to replace.
         *
         * @param selectedAttack the existing attack to be removed.
         * @throws Exception if the replacement logic encounters an error.
         */
        void onReplace(Attack selectedAttack) throws Exception;

        /**
         * Retrieves the Bugemon that is currently undergoing the move replacement.
         *
         * @return the {@link Bugemon} target.
         */
        Bugemon getTargetedBugemon();
    }
}
