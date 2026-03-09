package ulb.controllers.combat;

import ulb.controllers.Controller;
import ulb.controllers.MetaController;
import ulb.views.combat.VictoryView;

import java.io.IOException;

public class VictoryController extends Controller<VictoryView> {

    public VictoryController(MetaController metaController) throws IOException {
        super(metaController, new VictoryView());
        this.view.setVictoryController(this);
    }

    public void continueGame() throws Exception {
        this.metaController.onCombatFinished();
    }
}