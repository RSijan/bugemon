package ulb.controllers.reward;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.AttackReward;
import ulb.models.TargetedReward;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.views.reward.ReplaceAttackScreenView;

import java.io.IOException;

@Singleton
public class ReplaceAttackScreenController extends Controller<ReplaceAttackScreenView> implements ReplaceAttackScreenView.Listener {
    TargetedReward reward;
    Bugemon targetedBugemon;

    @Inject
    public ReplaceAttackScreenController(IMetaController metaController) throws IOException {
        super(metaController, new ReplaceAttackScreenView());
        this.view.setListener(this);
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
    public void beforeShow() {
        this.view.loadData();
    }

    public void onReplace(Attack attackToReplace) throws Exception {
        if (reward instanceof AttackReward && targetedBugemon != null) {
            int index = targetedBugemon.getMoveSet().indexOf(attackToReplace);
            if (index != -1) {
                ((AttackReward) reward).setIndexToReplace(index);
                reward.apply(targetedBugemon);
                metaController.nextStep();
            }
        }
    }
}
