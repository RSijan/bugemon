package ulb.views.reward;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.image.ImageView;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import ulb.controllers.reward.FloorRewardScreenController;
import ulb.models.Reward;
import ulb.views.View;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import static ulb.config.Config.REWARD_SELECTION_SCREEN_FXML_PATH;

// Set les labels selon les rewards
// Set les images qui vont avec
public class FloorRewardSelectionScreenView extends View implements Initializable {
    private Listener listener;
    @FXML
    private ImageView rewardImage1;
    @FXML
    private ImageView rewardImage2;
    @FXML
    private ImageView rewardImage3;
    @FXML
    private Label reward1Name;
    @FXML
    private Label reward1Desc;
    @FXML
    private Label reward2Name;
    @FXML
    private Label reward2Desc;
    @FXML
    private Label reward3Name;
    @FXML
    private Label reward3Desc;

    public interface Listener {

        void chooseReward(int i) throws Exception;
    }

    public FloorRewardSelectionScreenView() throws IOException {
        super(REWARD_SELECTION_SCREEN_FXML_PATH);
        this.listener = null;
    }

    public FloorRewardSelectionScreenView(String fxmlPath) throws IOException {
        super(fxmlPath);
    }

    @Override
    protected String getTitle() {
        return "Choisissez une récompense.";
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    public void setListener(FloorRewardScreenController listener) {
        this.listener = listener;
    }

    public void setRewards(List<Reward> rewards) {
        try {
            if (rewards.size() != 3) {
                throw new Exception("Reward count is not 3.");
            }

            rewardImage1.setImage(rewards.get(0).getImage());
            rewardImage2.setImage(rewards.get(1).getImage());
            rewardImage3.setImage(rewards.get(2).getImage());

            reward1Name.setText(rewards.get(0).getName());
            reward2Name.setText(rewards.get(1).getName());
            reward3Name.setText(rewards.get(2).getName());

            reward1Desc.setText(rewards.get(0).getDesc());
            reward2Desc.setText(rewards.get(1).getDesc());
            reward3Desc.setText(rewards.get(2).getDesc());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void reward1Choosen(MouseEvent mouseEvent) throws Exception {
        listener.chooseReward(0);
    }

    public void reward2Choosen(MouseEvent mouseEvent) throws Exception { listener.chooseReward(1); }

    public void reward3Choosen(MouseEvent mouseEvent) throws Exception { listener.chooseReward(2); }
}
