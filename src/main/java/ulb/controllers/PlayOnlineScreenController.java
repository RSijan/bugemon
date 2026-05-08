package ulb.controllers;

import com.google.inject.Inject;
import ulb.views.PlayOnlineScreenView;

import java.io.IOException;

public class PlayOnlineScreenController extends Controller<PlayOnlineScreenView> implements PlayOnlineScreenView.Listener {

    @Inject
    public PlayOnlineScreenController(final IMetaController metaController) throws IOException{
        super(metaController, new PlayOnlineScreenView());
        this.view.setListener(this);
    }

    /**
     * Navigates back to the title screen and resets the form.
     */
    public void showTitleScreen() {
        this.metaController.returnTitleScreen();
    }
    public void showHostGameScreen() {this.metaController.hostGame();}
    public void showLobbyScreen() {this.metaController.lobbyScreen();}
}
