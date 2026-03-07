package ulb.controllers;

import ulb.models.TargetedReward;
import ulb.views.BugemonRewardScreenView;

import java.io.IOException;

public class BugemonRewardScreenController extends Controller<BugemonRewardScreenView> {

    TargetedReward reward;

    public BugemonRewardScreenController(MetaController metaController) throws IOException{
        super(metaController, new BugemonRewardScreenView());
        this.view.setController(this);
    }

    public TargetedReward getReward() {
        return reward;
    }

    public void setReward(TargetedReward reward) {
        this.reward = reward;
    }

    @Override
    public void onShow() {
        this.view.loadData();
    }
}
