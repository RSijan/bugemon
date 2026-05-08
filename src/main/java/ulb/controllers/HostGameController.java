package ulb.controllers;


import com.google.inject.Inject;
import ulb.views.HostGameView;

import java.io.IOException;

public class HostGameController extends Controller<HostGameView> implements HostGameView.Listener {

    @Inject
    public HostGameController(final IMetaController metaController) throws IOException{
        super(metaController, new HostGameView());
        this.view.setListener(this);
    }


    public void showPlayOnlineScreen() {
        this.metaController.playOnline();
    }


}
