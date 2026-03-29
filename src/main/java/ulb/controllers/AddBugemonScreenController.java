package ulb.controllers;

import ulb.views.AddBugemonScreenView;
import ulb.views.TitleScreenView;

import java.io.IOException;

public class AddBugemonScreenController extends Controller<AddBugemonScreenView> {

    public AddBugemonScreenController(MetaController metaController) throws IOException {
        super(metaController, new AddBugemonScreenView());
        this.view.setController(this);

    }
    public void showTitleScreen(){
        this.metaController.switchScene(MetaController.Scenes.TITLE_SCREEN);
    }
}
