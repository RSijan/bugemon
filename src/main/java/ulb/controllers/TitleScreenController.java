package ulb.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.views.TitleScreenView;
import java.io.IOException;

@Singleton
public class TitleScreenController extends Controller<TitleScreenView> implements TitleScreenView.Listener {

    /**
     * Constructs a title screen controller by injecting the necessary dependencies.
     * Initializes the view and sets up the listener for handling title screen interactions.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @throws IOException if an error occurs during view initialization
     */
    @Inject
    public TitleScreenController(IMetaController metaController) throws IOException {
        super(metaController, new TitleScreenView());
        this.view.setListener(TitleScreenController.this);
    }

    /**
     * Initiates team selection by delegating to the meta controller.
     */
    public void selectTeam() {
        this.metaController.selectTeam();
    }

    /**
     * Initiates adding a bugemon by delegating to the meta controller.
     */
    public void addBugemon() {
        this.metaController.addBugemon();
    }

    /**
     * Quits the game by delegating to the meta controller.
     */
    public void quitGame() {
        this.metaController.quit();
    }
}
