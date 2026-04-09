package ulb.views.reward;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import ulb.models.Reward;
import ulb.utils.SpriteUtils;
import ulb.views.View;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import ulb.config.Config;

/**
 * View responsible for displaying a selection of three potential rewards to the player
 * after completing a floor.
 * <p>
 * This screen updates labels and images dynamically based on the provided rewards
 * and notifies a listener when a choice is made.
 * </p>
 */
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

    /**
     * Constructs the floor reward selection view by loading the FXML layout.
     *
     * @throws IOException if the FXML resource cannot be loaded.
     */
    public FloorRewardSelectionScreenView() throws IOException {
        super(Config.REWARD_SELECTION_SCREEN_FXML_PATH);
        this.listener = null;
    }

    /**
     * Event handler triggered when the first reward option is chosen.
     *
     * @throws Exception if the listener fails to process the selection.
     */
    public void reward1Choosen() throws Exception {
        listener.chooseReward(0);
    }

    /**
     * Event handler triggered when the second reward option is chosen.
     *
     * @throws Exception if the listener fails to process the selection.
     */
    public void reward2Choosen() throws Exception {
        listener.chooseReward(1);
    }

    /**
     * Event handler triggered when the third reward option is chosen.
     *
     * @throws Exception if the listener fails to process the selection.
     */
    public void reward3Choosen() throws Exception {
        listener.chooseReward(2);
    }


    @Override
    protected String getTitle() {
        return "Choisissez une récompense.";
    }

    /**
     * Initializes the controller class. Required by {@link Initializable}.
     *
     * @param url            The location used to resolve relative paths for the root object.
     * @param resourceBundle The resources used to localize the root object.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }


    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /**
     * Updates the UI components with the data from the provided list of rewards.
     * <p>
     * This method expects exactly three rewards. It populates the names,
     * descriptions, and images for each option.
     * </p>
     *
     * @param rewards A list containing exactly 3 {@link Reward} objects.
     */
    public void setRewards(List<Reward> rewards) {
        if (rewards.size() != 3) {
            throw new IllegalArgumentException("Reward count is not 3.");
        }

        rewardImage1.setImage(SpriteUtils.orPlaceholder(rewards.get(0).getImage()));
        rewardImage2.setImage(SpriteUtils.orPlaceholder(rewards.get(1).getImage()));
        rewardImage3.setImage(SpriteUtils.orPlaceholder(rewards.get(2).getImage()));

        reward1Name.setText(rewards.get(0).getName());
        reward2Name.setText(rewards.get(1).getName());
        reward3Name.setText(rewards.get(2).getName());

        reward1Desc.setText(rewards.get(0).getDesc());
        reward2Desc.setText(rewards.get(1).getDesc());
        reward3Desc.setText(rewards.get(2).getDesc());
    }

    public void reward1Choosen(MouseEvent mouseEvent) {
        listener.chooseReward(0);
    }

    public void reward2Choosen(MouseEvent mouseEvent) {
        listener.chooseReward(1);
    }

    public void reward3Choosen(MouseEvent mouseEvent) {
        listener.chooseReward(2);
    }

    public interface Listener {
        void chooseReward(int i);
    }
}
