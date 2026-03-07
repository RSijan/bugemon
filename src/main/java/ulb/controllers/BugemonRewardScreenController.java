package ulb.controllers;

import ulb.views.BugemonRewardScreenView;

import java.io.IOException;

public class BugemonRewardScreenController extends Controller<BugemonRewardScreenView>{

    public BugemonRewardScreenController(MetaController metaController) throws IOException{
        super(metaController, new BugemonRewardScreenView());
        this.view.setController(this);
    }
}
