package ulb.controllers.tower;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.views.tower.FloorTextScreenView;

import java.io.IOException;

@Singleton
public class FloorNumberController extends Controller<FloorTextScreenView> {
    @Inject
    public FloorNumberController(IMetaController metaController) throws Exception {
        super(metaController, new FloorTextScreenView());
        this.view.setController(this);
    }

    /**
     * Skips the floor introduction screen and starts processing the first room.
     *
     */
    public void skipFloorScreen(){
        this.metaController.showMenuGame();
    }

    public String getFloorName(){
        return this.metaController.getFloorName();
    }

    @Override
    public void afterShow() {
        this.view.setNextFloorText();
    }

}