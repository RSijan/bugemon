package ulb.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.views.TitleScreenView;
import java.io.IOException;

/**
 * Controller responsible for the main entry point of the application.
 * <p>
 * This class manages the initial user interface displayed upon launching the game.
 * It serves as a simple navigation hub, delegating user actions—such as starting
 * the team selection process, opening the Bugémon creator, or exiting the
 * application—to the {@link IMetaController}.
 * </p>
 */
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
     * Initiates team editing by delegating to the meta controller.
     */
    public void editTeams() {
        this.metaController.editTeams();
    }

    /**
     * Quits the game by delegating to the meta controller.
     */
    public void quitGame() {
        this.metaController.quit();
    }
}
