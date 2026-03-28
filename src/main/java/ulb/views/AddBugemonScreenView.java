package ulb.views;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import ulb.controllers.AddBugemonScreenController;
import ulb.controllers.Controller;
import ulb.controllers.FloorRewardScreenController;

import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import static ulb.config.Config.ADD_BUGEMON_FXML_PATH;


public class AddBugemonScreenView extends View implements Initializable {

    private AddBugemonScreenController controller;

    @FXML
    private TextField nameField;

    @FXML
    private TextField typeField;

    @FXML
    private TextField HPField;

    @FXML
    private TextField attackField;

    @FXML
    private TextField defenseField;

    @FXML
    private  TextField spriteField;

    @FXML
    private  TextField attackField1;
    @FXML
    private  TextField attackField2;
    @FXML
    private  TextField attackField3;


    public AddBugemonScreenView() throws IOException {
        super(ADD_BUGEMON_FXML_PATH);
    }

    @Override
    protected String getTitle() {
        return "Ajouter un Bugemon";
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    public void setController(AddBugemonScreenController controller) {
        this.controller = controller;
    }
}
