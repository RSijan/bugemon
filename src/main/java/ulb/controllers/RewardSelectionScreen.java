package ulb.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import ulb.models.Reward;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

// Set les labels selon les rewards
// Set les images qui vont avec
public class RewardSelectionScreen implements Initializable {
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

    private List<Reward> rewards;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    public void setRewards(List<Reward> rewards) {
        // TODO REMOVE
        this.rewards = rewards;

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
            System.out.println("Reward count is not 3");
        }
    }

    public void reward1Choosen(MouseEvent mouseEvent) {
        rewards.getFirst().applyReward();
    }

    public void reward2Choosen(MouseEvent mouseEvent) {
        rewards.get(1).applyReward();

    }

    public void reward3Choosen(MouseEvent mouseEvent) {
        rewards.get(2).applyReward();

    }
}
