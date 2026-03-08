package ulb.views.combat;

import java.io.IOException;

import javafx.fxml.FXML;

import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.TextArea;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import ulb.controllers.combat.AutoCombatController;
import ulb.models.bugemon.Bugemon;
import ulb.models.combat.CombatStep;
import ulb.models.combat.StepType;
import ulb.views.View;
import ulb.models.Type;

import ulb.config.Config;

public class AutoCombatFXMLController extends View {
    @FXML private ImageView playerSprite;
    @FXML private ImageView typeBugemonPlayer;
    @FXML private Label playerNameLabel;
    @FXML private ProgressBar playerHpBar;
    @FXML private Label playerHpLabel;

    @FXML private ImageView enemySprite;
    @FXML private ImageView typeBugemonEnemy;
    @FXML private Label enemyNameLabel;
    @FXML private ProgressBar enemyHpBar;
    @FXML private Label enemyHpLabel;

    @FXML private TextArea combatLogArea;
    @FXML private Button nextButton;

    private AutoCombatController controller;

    public AutoCombatFXMLController() throws IOException {
        super(Config.AUTO_COMBAT_FXML_PATH);
        this.controller = null;
    }

    public void setController(AutoCombatController controller) {
        this.controller = controller;
    }

    @Override
    protected String getTitle() {
        return "Auto Combat";
    }

    public void initializeUI(){
        reset();
        updateUI();
    }

    public void updateUI(){
        //update player side
        Bugemon activeBugemon = controller.getActivePlayerBugemon();
        if (activeBugemon != null){
            playerNameLabel.setText(activeBugemon.getName());
            playerHpBar.setProgress((double) activeBugemon.getCurrentHP() / activeBugemon.getMaxHP());
            playerHpLabel.setText("HP: " + Integer.toString(activeBugemon.getCurrentHP()) + "/" + Integer.toString(activeBugemon.getMaxHP()));
            if (activeBugemon.getImagePath() != null && !activeBugemon.getImagePath().isEmpty()) {
                playerSprite.setImage(new Image(activeBugemon.getImagePath()));
            } else {
                playerSprite.setImage(null);
            }
            typeBugemonPlayer.setImage(new Image(getTypeImagePath(activeBugemon.getType())));
        } else {
            playerNameLabel.setText("No active Bugémon");
            playerHpBar.setProgress(0.0);
            playerHpLabel.setText("HP: 0/0");
            playerSprite.setImage(null);
        }

        //update enemy side
        Bugemon activeEnemyBugemon = controller.getActiveEnemyBugemon();
        if (activeEnemyBugemon != null){
            enemyNameLabel.setText(activeEnemyBugemon.getName());
            enemyHpBar.setProgress((double) activeEnemyBugemon.getCurrentHP() / activeEnemyBugemon.getMaxHP());
            enemyHpLabel.setText("HP: " + Integer.toString(activeEnemyBugemon.getCurrentHP()) + "/" + Integer.toString(activeEnemyBugemon.getMaxHP()));
            if (activeEnemyBugemon.getImagePath() != null && !activeEnemyBugemon.getImagePath().isEmpty()) {
                enemySprite.setImage(new Image(activeEnemyBugemon.getImagePath()));
            } else {
                enemySprite.setImage(null);
            }
            typeBugemonEnemy.setImage(new Image(getTypeImagePath(activeEnemyBugemon.getType())));
        } else {
            enemyNameLabel.setText("No active Bugémon");
            enemyHpBar.setProgress(0.0);
            enemyHpLabel.setText("HP: 0/0");
            enemySprite.setImage(null);
        }

    }

    /**
     * Returns the path of the image corresponding to the Bugémon's type.
     * @param type The Bugémon's type (e.g., "Fire", "Water", "Plant")
     * @return The path to the image as a String
     */
    private String getTypeImagePath(Type type) {
        if (type == null) return null;

        switch (type) {
            case PYRO:
                return "src/main/resources/ulb/assets/png/typeImages/Pyro.png";
            case FLORA:
                return "src/main/resources/ulb/assets/png/typeImages/Flora.png";
            case AQUA:
                return "src/main/resources/ulb/assets/png/typeImages/Aqua.png";
            case LITHO:
                return "src/main/resources/ulb/assets/png/typeImages/Litho.png";
            default:
                return "/images/types/unknown.png"; // TODO: à enlever
        }
    }

    @FXML
    public void onNextClicked() throws Exception {
        CombatStep step = controller.onNextStepRequested();
        if (step != null) {
            combatLogArea.appendText(step.getMessage() + "\n");
            updateUI();
            if (step.getStepType() == StepType.END) {
                nextButton.setDisable(true);
                controller.endCombat();
            }
        }
    }

    private void reset() {
        playerNameLabel.setText("");
        playerHpBar.setProgress(0.0);
        playerHpLabel.setText("");
        playerSprite.setImage(null);

        enemyNameLabel.setText("");
        enemyHpBar.setProgress(0.0);
        enemyHpLabel.setText("");
        enemySprite.setImage(null);

        combatLogArea.clear();

        nextButton.setDisable(false);
    }
}