package ulb.controllers;

import ulb.App;
import ulb.models.*;
import ulb.models.bugemon.Bugemon;
import ulb.views.BugemonRewardScreenView;

import java.io.IOException;
import java.util.List;

public class BugemonRewardScreenController extends Controller<BugemonRewardScreenView> {

    TargetedReward reward;

    public BugemonRewardScreenController(MetaController metaController) throws IOException {
        super(metaController, new BugemonRewardScreenView());
        this.view.setController(this);
    }

    public TargetedReward getReward() {
        return reward;
    }

    public void setReward(TargetedReward reward) {
        this.reward = reward;
    }

    public void onBugemonSelected(Bugemon bugemon) {
        if (reward instanceof AttackReward) {
            metaController.getReplaceAttackScreenController().setReward(reward);
            metaController.getReplaceAttackScreenController().setTargetedBugemon(bugemon);
            metaController.switchScene(MetaController.Scenes.REPLACE_ATTACK_SCREEN);
        } else {
            reward.apply(bugemon);
            metaController.switchScene(MetaController.Scenes.FLOOR_TEXT_SCREEN);
        }
    }

    @Override
    public void onShow() {
        this.view.loadData();
    }
}
