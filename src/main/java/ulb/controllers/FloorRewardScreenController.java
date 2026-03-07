package ulb.controllers;

import ulb.views.FloorRewardSelectionScreenView;

import java.io.IOException;

public class FloorRewardScreenController extends Controller<FloorRewardSelectionScreenView> {

    public FloorRewardScreenController(MetaController metaController) throws IOException {
        super(metaController, new FloorRewardSelectionScreenView());
        this.view.setController(this);
    }

}
