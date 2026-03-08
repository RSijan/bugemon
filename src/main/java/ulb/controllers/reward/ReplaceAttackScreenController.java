package ulb.controllers.reward;

import ulb.controllers.Controller;
import ulb.controllers.MetaController;
import ulb.models.AttackReward;
import ulb.models.TargetedReward;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.views.reward.ReplaceAttackScreenView;

import java.io.IOException;

public class ReplaceAttackScreenController extends Controller<ReplaceAttackScreenView> {


    TargetedReward reward;
    Bugemon targetedBugemon;

    public ReplaceAttackScreenController(MetaController metaController) throws IOException {
        super(metaController, new ReplaceAttackScreenView());
        this.view.setController(this);
    }

    public TargetedReward getReward() {
        return reward;
    }

    public void setReward(TargetedReward reward) {
        this.reward = reward;
    }

    public Bugemon getTargetedBugemon() {
        return targetedBugemon;
    }

    public void setTargetedBugemon(Bugemon targetedBugemon) {
        this.targetedBugemon = targetedBugemon;
    }

    @Override
    public void onShow() {
        this.view.loadData();
    }

    public void onReplace(Attack attackToReplace) {
        if (reward instanceof AttackReward && targetedBugemon != null) {
            int index = targetedBugemon.getMoveSet().indexOf(attackToReplace);
            if (index != -1) {
                ((AttackReward) reward).setIndexToReplace(index);
                reward.apply(targetedBugemon);
                metaController.switchScene(MetaController.Scenes.FLOOR_TEXT_SCREEN);
            }
        }
    }
}
