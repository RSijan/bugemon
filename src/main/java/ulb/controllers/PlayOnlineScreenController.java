package ulb.controllers;

import com.google.inject.Inject;
import ulb.views.PlayOnlineScreenView;
import ulb.network.service.NetworkService;

import java.io.IOException;

public class PlayOnlineScreenController extends Controller<PlayOnlineScreenView> implements PlayOnlineScreenView.Listener {

    // TODO : a modifier ou enlever
    private static final String SERVER_IP = "127.0.0.1"; // 127.0.0.1 = Ton propre ordinateur (localhost)
    private static final int SERVER_PORT = 8080;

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
    public void showLobbyScreen() {this.metaController.lobbyScreen();}
}
