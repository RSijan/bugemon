package ulb.controllers;

import javafx.stage.Stage;
import ulb.views.View;

public abstract class Controller<T extends View> {

    protected final IMetaController metaController;
    protected final T view;

    public Controller(IMetaController metaController, T view) {
        this.metaController = metaController;
        this.view = view;
    }

    public void show(Stage stage) {
         onShow(); this.view.show(stage);
    }

    public void onShow() {}
}
