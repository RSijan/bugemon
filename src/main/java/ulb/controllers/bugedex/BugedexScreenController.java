package ulb.controllers.bugedex;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.services.bugedex.BugedexService;
import ulb.views.bugedex.BugedexScreenView;

import java.io.IOException;

/**
 * Controller responsible for managing the Bugedex screen.
 * Connects the view with the service to display available Bugemons.
 */
@Singleton
public class BugedexScreenController extends Controller<BugedexScreenView> implements BugedexScreenView.Listener {

    private final BugedexService bugedexService;

    /**
     * Initializes the controller with necessary dependencies and the view.
     *
     * @param metaController main controller for navigation
     * @param bugedexService service providing data
     * @throws IOException if view loading fails
     */
    @Inject
    public BugedexScreenController(IMetaController metaController, BugedexService bugedexService) throws IOException {
        super(metaController, new BugedexScreenView());
        this.bugedexService = bugedexService;
        this.view.setListener(this);
    }

    /**
     * Called after the view is shown.
     * Populates the catalog with starter Bugemons when the screen is displayed.
     */
    @Override
    public void afterShow() {
        this.view.displayCatalog(bugedexService.getSelectableAtGameStart());
    }

    /**
     * Returns to the title screen.
     */
    @Override
    public void returnTitleScreen() {
        this.metaController.returnTitleScreen();
    }
}