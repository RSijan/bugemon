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

import java.util.stream.Stream;

@Singleton
public class BugemonRewardScreenController extends Controller<BugemonRewardScreenView> implements IBugemonRewardScreenController {
    final PlayerState playerState;
    final ReplaceAttackScreenController replaceAttackScreenController;
    TargetedReward reward;

    @Inject
    public BugemonRewardScreenController(IMetaController metaController, BugemonRewardScreenView view, PlayerState playerState, ReplaceAttackScreenController replaceAttackScreenController) {
        super(metaController, view);
        this.playerState = playerState;
        this.replaceAttackScreenController = replaceAttackScreenController;
    }

    public TargetedReward getReward() {
        return reward;
    }

    public void setReward(TargetedReward reward) {
        this.reward = reward;
    }

    public void onBugemonSelected(Bugemon bugemon) throws Exception {
        if (reward instanceof AttackReward) {
            replaceAttackScreenController.setReward(reward);
            replaceAttackScreenController.setTargetedBugemon(bugemon);
            metaController.switchScene(Scenes.REPLACE_ATTACK_SCREEN);
        } else {
            reward.apply(bugemon);
            metaController.showMenuGame();
        }
    }

    @Override
    public void beforeShow() {
        this.view.loadData();
    }

    public Stream<Bugemon> getBugemons() {
        return playerState.getTeam().stream();
    }
}
