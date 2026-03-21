package ulb.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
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

@Singleton
public class TitleScreenController extends Controller<TitleScreenView> {
    @Inject
    public TitleScreenController(IMetaController metaController) throws IOException {
        super(metaController, new TitleScreenView());
        this.view.setController(this);
    }

    public void selectTeam() {
        this.metaController.selectTeam();
    }
    public void quitGame() {
        this.metaController.quit();
    }
}
