package ulb.controllers;

import ulb.PlayerState;
import ulb.models.Bugemon;
import ulb.models.GameObjectReward;
import ulb.models.Reward;
import ulb.models.StatReward;
import ulb.models.team.BugemonSelector;
import ulb.utils.SpriteUtils;
import ulb.views.TitleScreenView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TitleScreenController extends Controller<TitleScreenView>{


    public TitleScreenController(MetaController metaController) throws IOException {
        super(metaController, new TitleScreenView());
        this.view.setController(this);

    }

    public void startGame() {
        this.metaController.startNewGame();
    }

    public void quitGame() {
        this.metaController.quit();
    }

    public void rewardTest() {
        // For testing purposes, generate some random rewards and some random bugemons to apply those rewards to

        List<Reward> rewards = new ArrayList<>();
        List<Bugemon> bugemons = BugemonSelector.extractAllBugemons();

        bugemons.stream().limit(6).forEach(x -> PlayerState.getInstance().getTeam().addBugemon(x));

        Random random = new Random();

        for (int i = 0; i < 3; i++) {
            if (random.nextInt() % 2 == 0) {
                rewards.add(StatReward.getRandom());
            } else {
                rewards.add(GameObjectReward.getRandom());
            }
        }

        this.metaController.getFloorRewardScreenController().setRewards(rewards);
        this.metaController.switchScene(MetaController.Scenes.FLOOR_REWARD_SCREEN);
    }
}
