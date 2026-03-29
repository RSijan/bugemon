package ulb.controllers.reward;

import com.google.inject.ImplementedBy;
import ulb.models.TargetedReward;
import ulb.models.bugemon.Bugemon;

import java.util.stream.Stream;

@ImplementedBy(BugemonRewardScreenController.class)
public interface IBugemonRewardScreenController {
    TargetedReward getReward();
    void setReward(TargetedReward reward);

    void onBugemonSelected(Bugemon bugemon) throws Exception;
    Stream<Bugemon> getBugemons();
}
