package ulb.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.views.AddBugemonScreenView;
import ulb.views.TitleScreenView;


import java.io.IOException;

@Singleton
public class AddBugemonScreenController extends Controller<AddBugemonScreenView> {
    @Inject
    public AddBugemonScreenController(IMetaController metaController) throws IOException {
        super(metaController, new AddBugemonScreenView());
        this.view.setController(this);

    }
    public void showTitleScreen(){
        this.metaController.quitAddBugemon();
    }
}
