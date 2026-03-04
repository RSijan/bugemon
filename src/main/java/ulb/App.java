package ulb;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import ulb.config.Config;
import ulb.controllers.RewardSelectionScreen;
import ulb.models.*;
import ulb.utils.SpriteUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class App extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("Bugémon");

        FXMLLoader loader = new FXMLLoader(getClass().getResource(Config.REWARD_SELECTION_SCREEN_FXML_PATH));
        AnchorPane root = loader.load();
        RewardSelectionScreen rewardSelectionScreenController = loader.getController();
        Scene scene = new Scene(root);

        List<Reward> rewards = new ArrayList<Reward>();
        List<String> bugemons = SpriteUtils.loadBugemonsSprites();

        Random random = new Random();

        for (int i = 0; i < 3; i++) {
            if (random.nextInt() % 2 == 0) {
                rewards.add(StatReward.getRandom());
            } else {
                rewards.add(GameObjectReward.getRandom());
            }
        }
        System.out.println(rewards);
        rewardSelectionScreenController.setRewards(rewards);
        stage.setScene(scene);
        stage.show();

        // can't be done before showing the scene
        stage.setMinWidth(stage.getWidth());
        stage.setMinHeight(stage.getHeight());
    }
}
