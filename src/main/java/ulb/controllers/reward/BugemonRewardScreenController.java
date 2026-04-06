package ulb.controllers.reward;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.controllers.Scenes;
import ulb.models.AttackReward;
import ulb.models.TargetedReward;
import ulb.models.bugemon.Bugemon;
import ulb.views.reward.BugemonRewardScreenView;
import java.io.IOException;
import java.util.stream.Stream;

@Singleton
public class BugemonRewardScreenController extends Controller<BugemonRewardScreenView> implements BugemonRewardScreenView.Listener {

    final PlayerState playerState;
    final ReplaceAttackScreenController replaceAttackScreenController;
    TargetedReward reward;

    @Inject
    public BugemonRewardScreenController(IMetaController metaController, PlayerState playerState, ReplaceAttackScreenController replaceAttackScreenController) throws IOException {
        super(metaController, new BugemonRewardScreenView());
        this.playerState = playerState;
        this.replaceAttackScreenController = replaceAttackScreenController;
        this.view.setListener(this);
    }

    public void onBugemonSelected(Bugemon bugemon) throws Exception {
        if (reward instanceof AttackReward) {
            replaceAttackScreenController.setReward(reward);
            replaceAttackScreenController.setTargetedBugemon(bugemon);
            metaController.switchScene(Scenes.REPLACE_ATTACK_SCREEN);
        } else {
            reward.apply(bugemon);
            metaController.nextStep();
        }
    }

    @Override
    public void beforeShow() {
        this.view.loadData();
    }

    public TargetedReward getReward() {
        return reward;
    }

    public String getRewardName(){
        return reward.getName();
    }

    public String getRewardDesc(){
        return reward.getDesc();
    }

    public void setReward(TargetedReward reward) {
        this.reward = reward;
    }

    public Stream<Bugemon> getBugemons() {
        return playerState.streamBugemon();
    }
}
