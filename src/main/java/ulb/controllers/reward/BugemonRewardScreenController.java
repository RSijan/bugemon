package ulb.controllers.reward;

import ulb.controllers.Controller;
import ulb.controllers.MetaController;
import ulb.models.AttackReward;
import ulb.models.TargetedReward;
import ulb.views.reward.BugemonRewardScreenView;
import ulb.models.bugemon.Bugemon;
import java.io.IOException;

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
