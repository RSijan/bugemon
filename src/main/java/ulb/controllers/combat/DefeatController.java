package ulb.controllers.combat;

import ulb.controllers.Controller;
import ulb.controllers.MetaController;
import ulb.views.combat.DefeatView;

import java.io.IOException;

public class DefeatController extends Controller<DefeatView> {

    public DefeatController(MetaController metaController) throws IOException {
        super(metaController, new DefeatView());
        this.view.setDefeatController(this);
    }

    public void continueGame() throws Exception {
        this.metaController.onCombatFinished();
    }
}
