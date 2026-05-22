package ulb.controllers.bugedex;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.services.bugedex.BugedexService;
import ulb.views.bugedex.BugedexScreenView;

import java.io.IOException;

@Singleton
public class BugedexScreenController extends Controller<BugedexScreenView> implements BugedexScreenView.Listener {

    private final BugedexService bugedexService;

    @Inject
    public BugedexScreenController(IMetaController metaController, BugedexService bugedexService) throws IOException {
        super(metaController, new BugedexScreenView());
        this.bugedexService = bugedexService;
        this.view.setListener(this);
    }

    @Override
    public void afterShow() {
        this.view.displayCatalog(bugedexService.getSelectableAtGameStart());
    }

    @Override
    public void returnTitleScreen() {
        this.metaController.returnTitleScreen();
    }
}