package ulb.controllers;

import ulb.views.TitleScreenView;

import java.io.IOException;

public class TitleScreenController extends Controller<TitleScreenView>{


    public TitleScreenController(MetaController metaController) throws IOException {
        super(metaController, new TitleScreenView());
        this.view.setController(this);

    }

    public void startGame() {
        this.metaController.startNewGame();
    }

    public void quitGame() {
        this.metaController.quit();
    }
}
