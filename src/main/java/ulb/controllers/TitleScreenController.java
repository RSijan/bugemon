package ulb.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.views.TitleScreenView;

import java.io.IOException;

@Singleton
public class TitleScreenController extends Controller<TitleScreenView> {
    @Inject
    public TitleScreenController(IMetaController metaController) throws IOException {
        super(metaController, new TitleScreenView());
        this.view.setController(this);
    }

    public void selectTeam() {
        this.metaController.selectTeam();
    }

    public void addBugemon() {this.metaController.addBugemon();}

    public void quitGame() {
        this.metaController.quit();
    }
}
