package ulb.controllers;

import com.google.inject.Inject;
import ulb.views.HostGameView;
import ulb.views.LobbyScreenView;

import java.io.IOException;

public class LobbyScreenController extends Controller<LobbyScreenView> implements LobbyScreenView.Listener {

    @Inject
    public LobbyScreenController(final IMetaController metaController) throws IOException {
        super(metaController, new LobbyScreenView());
        this.view.setListener(this);
    }

    public void showPlayOnlineScreen() {this.metaController.playOnline();}

}
