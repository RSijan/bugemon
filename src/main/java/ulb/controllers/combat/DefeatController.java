package ulb.controllers.combat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.views.combat.DefeatView;
import java.io.IOException;

/**
 * Controller responsible for managing the defeat screen after a combat loss.
 * <p>
 * This controller handles the user's decision to proceed after being defeated,
 * triggering the necessary transitions through the {@link IMetaController}.
 * </p>
 */
@Singleton
public class DefeatController extends Controller<DefeatView> implements DefeatView.Listener {

    /**
     * Constructs a defeat controller by injecting the necessary dependencies.
     * Initializes the view and sets up the listener for handling defeat screen interactions.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @throws IOException if an error occurs during view initialization
     */
    @Inject
    public DefeatController(IMetaController metaController) throws IOException {
        super(metaController, new DefeatView());
        this.view.setListener(this);
    }

    /**
     * Continues the game after a defeat by notifying the meta controller of the combat outcome.
     * This typically transitions back to the tower floor or another appropriate screen.
     *
     * @throws Exception if an error occurs during the continuation process
     */
    public void continueGame() throws Exception {
        this.metaController.onCombatFinished(false);
    }
}
