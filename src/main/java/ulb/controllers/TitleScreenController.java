package ulb.controllers;

import ulb.PlayerState;
import ulb.config.Config;
import ulb.models.*;
import ulb.models.attack.Attack;
import ulb.models.attack.MoveSetFullException;
import ulb.models.bugemon.Bugemon;
import ulb.models.parsers.AttackParser;
import ulb.models.AttackReward;
import ulb.models.Reward;
import ulb.models.StatReward;
import ulb.models.team.BugemonSelector;
import ulb.views.TitleScreenView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class TitleScreenController extends Controller<TitleScreenView> {


    public TitleScreenController(MetaController metaController) throws IOException {
        super(metaController, new TitleScreenView());
        this.view.setController(this);

    }

    public void selectTeam() {
        this.metaController.selectTeam();
    }
    public void startGame() {this.metaController.startNewGame();}
    public void addBugemon() {this.metaController.startNewGame();} //TODO arranger le hardcode
    public void quitGame() {
        this.metaController.quit();
    }

    public void rewardTest() {
        // For testing purposes, generate some random rewards and some random bugemons to apply those rewards to

        List<Reward> rewards = new ArrayList<>();
        List<Bugemon> bugemons = BugemonSelector.extractAllBugemons();
        List<Attack> allAttacks = AttackParser.parseAttacks(Objects.requireNonNull(AttackReward.class.getResource(Config.ATTACKS_JSON_PATH)));

        Random randomAttackGenerator = new Random();
        for (int i = 0; i < 6 && i < bugemons.size(); i++) {
            Bugemon bugemon = bugemons.get(i);
            try {
                for (int j = 0; j < 3; j++) {
                    Attack randomAttack = allAttacks.get(randomAttackGenerator.nextInt(allAttacks.size()));
                    while (bugemon.getMoveSet().contains(randomAttack)) {
                        randomAttack = allAttacks.get(randomAttackGenerator.nextInt(allAttacks.size()));
                    }
                    bugemon.learnAttack(randomAttack);
                }
            } catch (MoveSetFullException e) {
                e.printStackTrace();
            }
        }

        bugemons.stream().limit(6).forEach(x -> PlayerState.getInstance().getTeam().addBugemon(x));

        rewards.add(StatReward.getRandom());
        rewards.add(GameObjectReward.getRandom());
        rewards.add(AttackReward.getRandom());

        this.metaController.getFloorRewardScreenController().setRewards(rewards);
        this.metaController.switchScene(MetaController.Scenes.FLOOR_REWARD_SCREEN);
    }
}
