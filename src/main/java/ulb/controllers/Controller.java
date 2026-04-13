package ulb.controllers;

import javafx.stage.Stage;
import ulb.views.View;

/**
 * Abstract base class for all controllers in the application.
 * <p>
 * This class implements a generic pattern to link a controller with its specific
 * {@link View} type. It provides a structured lifecycle for displaying scenes,
 * utilizing {@code beforeShow()} and {@code afterShow()} hooks to allow
 * subclasses to manage data loading and UI initialization consistently.
 * </p>
 * * @param <T> the specific type of {@link View} managed by this controller
 */
public abstract class Controller<T extends View> {

    protected final IMetaController metaController;
    protected final T view;

    /**
     * Constructs a base controller with the meta controller and associated view.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @param view the view associated with this controller
     */
    protected Controller(IMetaController metaController, T view) {
        this.metaController = metaController;
        this.view = view;
    }

    /**
     * Displays the view on the provided stage, calling beforeShow() and afterShow() hooks.
     *
     * @param stage the JavaFX stage to display the view on
     */
    public void show(Stage stage) {
        beforeShow();
        this.view.show(stage);
        afterShow();
    }

    /**
     * Hook method called before the view is shown.
     * Subclasses can override this to perform setup before display.
     */
    public void beforeShow() {
    }

    /**
     * Hook method called after the view is shown.
     * Subclasses can override this to perform additional setup after display.
     */
    public void afterShow() {
    }
}
