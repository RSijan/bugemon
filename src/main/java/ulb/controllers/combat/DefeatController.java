package ulb.controllers.combat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.controllers.MetaController;
import ulb.views.combat.DefeatView;

import java.io.IOException;

@Singleton
public class DefeatController extends Controller<DefeatView> {
    @Inject
    public DefeatController(IMetaController metaController) throws IOException {
        super(metaController, new DefeatView());
        this.view.setDefeatController(this);
    }

    public void continueGame() throws Exception {
        this.metaController.onCombatFinished();
    }
}
