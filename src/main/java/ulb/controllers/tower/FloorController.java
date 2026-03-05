package ulb.controllers.tower;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ulb.controllers.Controller;
import ulb.controllers.MetaController;
import ulb.models.tower.Floor;
import ulb.views.tower.FloorTextScreenView;

import java.io.IOException;


public class FloorController extends Controller<FloorTextScreenView> {

    private Floor floor;

    public FloorController(MetaController metaController) throws IOException {
        super(metaController, new FloorTextScreenView());
        this.view.setController(this);
        this.floor = new Floor();
        this.view.setNextFloorText();
    }



    public void skipFloorScreen(){

        this.metaController.switchScene(MetaController.Scenes.FLOOR_TEXT_SCREEN);

        while( !this.floor.isCompleted()){
            this.floor.goToNextRoom();
        }


        System.out.println("Floor completed" + this.floor.getFloorNumber());


        if (this.floor.isTowerCompleted()){
            System.out.println("Tower completed" + this.floor.getFloorNumber());
            this.floor = new Floor();
            this.view.setNextFloorText();
            this.metaController.switchScene(MetaController.Scenes.TITLE_SCREEN);
        } else {
            this.floor.goToNextFloor();
            this.view.setNextFloorText();
            this.metaController.switchScene(MetaController.Scenes.FLOOR_TEXT_SCREEN);
        }

    }


    public String getFloorName(){
        return this.floor.getFloorName();
    }






}
