package ulb;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import ulb.config.Config;
import ulb.controllers.RewardSelectionScreen;
import ulb.models.Bugemon;
import ulb.models.Reward;
import ulb.models.SampleReward;
import ulb.utils.SpriteUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
        List<Bugemon> bugemons = SpriteUtils.loadBugemonsSprites();

        for (int i = 0; i < 3; i++) {
            SampleReward reward = new SampleReward("David", "Augmente l'attaque du Bugémon actif de 10 jusqu'à la fin du combat.", new Image(bugemons.getFirst().getImagePath()));
            rewards.add(reward);
        }
        rewardSelectionScreenController.setRewards(rewards);
        stage.setScene(scene);
        stage.show();

        // can't be done before showing the scene
        stage.setMinWidth(stage.getWidth());
        stage.setMinHeight(stage.getHeight());
    }
}
