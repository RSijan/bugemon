package ulb.controllers.combat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.controllers.MetaController;
import ulb.views.combat.VictoryView;

import java.io.IOException;

@Singleton
public class VictoryController extends Controller<VictoryView> {
    @Inject
    public VictoryController(IMetaController metaController) throws IOException {
        super(metaController, new VictoryView());
        this.view.setVictoryController(this);
    }

    public void continueGame() throws Exception {
        this.metaController.onCombatFinished();
    }
}