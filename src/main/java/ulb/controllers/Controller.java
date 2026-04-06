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
        beforeShow();
        this.view.show(stage);
        afterShow();
    }

    public void beforeShow() {
    }

    public void afterShow() {
    }
}
