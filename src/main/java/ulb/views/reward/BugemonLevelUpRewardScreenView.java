package ulb.views.reward;

import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import ulb.controllers.reward.BugemonLevelUpRewardScreenController;
import ulb.models.StatReward;
import ulb.models.TargetedReward;
import ulb.models.bugemon.Bugemon;
import ulb.views.View;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import static ulb.config.Config.BUGEMON_LEVELUP_REWARDS_FXML_PATH;

public class BugemonLevelUpRewardScreenView extends View implements Initializable {

    private BugemonLevelUpRewardScreenController controller;

    @FXML
    private Label bugemonInfoLabel;

    @FXML
    private Button firstRewardButton;

    @FXML
    private Button secondRewardButton;

    @FXML
    private Button thirdRewardButton;

    @FXML
    private ImageView bugemonSprite;

    @Inject
    public BugemonLevelUpRewardScreenView() throws IOException {
        super(BUGEMON_LEVELUP_REWARDS_FXML_PATH);
        this.controller = null;
    }

    @Override
    protected String getTitle() {
        return "Choisissez une récompense";
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    public void setController(BugemonLevelUpRewardScreenController controller) {
        this.controller = controller;
        this.firstRewardButton.setOnAction(e -> {
            this.controller.setAndApplyReward(0);
        });
        this.secondRewardButton.setOnAction(e -> {
            this.controller.setAndApplyReward(1);
        });
        this.thirdRewardButton.setOnAction(e -> {
            this.controller.setAndApplyReward(2);
        });
    }

    public void loadData(Bugemon bugemon, List<List<TargetedReward>> rewards) {
        bugemonInfoLabel.setText(bugemon.getName() + " a atteint le niveau " + bugemon.getLevel() + " !");
        bugemonSprite.setImage(new Image(bugemon.getImagePath()));

        firstRewardButton.setText(formatRewardText(rewards.get(0)));
        secondRewardButton.setText(formatRewardText(rewards.get(1)));
        thirdRewardButton.setText(formatRewardText(rewards.get(2)));
    }

    private String formatRewardText(List<TargetedReward> rewards) {
        StringBuilder stringBuilder = new StringBuilder();
        for (TargetedReward reward : rewards) {
            if (reward instanceof StatReward statReward) {
                if (!stringBuilder.isEmpty()) {
                    stringBuilder.append(" ");
                }
                stringBuilder.append("+").append(statReward.getModifier()).append(" ");
                switch (statReward.getStat()) {
                    case HP -> stringBuilder.append("HP");
                    case ATTACK -> stringBuilder.append("Attaque");
                    case DEFENSE -> stringBuilder.append("Défense");
                    case INITIATIVE -> stringBuilder.append("Initiative");
                }
            } else {
                if (!stringBuilder.isEmpty()) {
                    stringBuilder.append(" ");
                }
                stringBuilder.append(reward.getName());
            }
        }
        return stringBuilder.toString();
    }
}