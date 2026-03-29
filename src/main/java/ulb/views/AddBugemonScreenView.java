package ulb.views;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

import ulb.controllers.AddBugemonScreenController;
import ulb.models.Type;

import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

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
    private ComboBox<Type> typeComboBox;

    @FXML
    private TextField hpField;

    @FXML
    private TextField attackField;

    @FXML
    private TextField defenceField;

    @FXML
    private Button spriteField;

    @FXML
    private ComboBox attack1ComboBox;
    @FXML
    private ComboBox attack2ComboBox;
    @FXML
    private ComboBox attack3ComboBox;

    @FXML
    private CheckBox starterCheckBox;
    boolean isStarter = starterCheckBox.isSelected();

    @FXML
    private Button backButton;

    @FXML
    private Button saveBugemonButton;


    public AddBugemonScreenView() throws IOException {
        super(ADD_BUGEMON_FXML_PATH);
        this.controller = null;
        this.backButton.setOnAction((e -> this.controller.showTitleScreen()));
    }

    @Override
    protected String getTitle() {
        return "Ajouter un Bugemon";
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        typeComboBox.getItems().addAll(Type.PYRO, Type.LITHO, Type.FLORA, Type.AQUA);

        attack1ComboBox.getItems().addAll("epee magique", "caca", "proute");
        attack2ComboBox.getItems().addAll("epee magique", "caca", "proute");
        attack3ComboBox.getItems().addAll("epee magique", "caca", "proute");

        backButton.setOnAction(e -> controller.showTitleScreen());
    }

    public void setController(AddBugemonScreenController controller) {
        this.controller = controller;
    }

    @FXML
    private void handleChooseSprite() {

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir un sprite");

        // Filtrer uniquement les images
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        // Ouvre la fenêtre
        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            spriteField.setText(file.getAbsolutePath());
        }
    }
}
