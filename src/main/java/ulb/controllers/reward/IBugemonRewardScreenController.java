package ulb.controllers.reward;

import com.google.inject.ImplementedBy;
import com.google.inject.Inject;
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

@ImplementedBy(BugemonRewardScreenController.class)
public interface IBugemonRewardScreenController {
    TargetedReward getReward();
    void setReward(TargetedReward reward);

    void onBugemonSelected(Bugemon bugemon) throws Exception;
    Stream<Bugemon> getBugemons();
}
