package ulb.views;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Button;
import ulb.config.Config;
import ulb.controllers.TitleScreenController;
import ulb.models.Bugemon;
import ulb.utils.SpriteUtils;

import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;



import static ulb.config.Config.TITLE_SCREEN_FXML_PATH;

public class TitleScreenView extends View implements Initializable {

    private TitleScreenController controller;

    @FXML
    private ImageView randomBugemonImage1;

    @FXML
    private ImageView randomBugemonImage2;

    @FXML
    private ImageView randomBugemonImage3;

    @FXML
    private Button newGameButton;

    @FXML
    private Button quitButton;


    public TitleScreenView() throws IOException {
        super(TITLE_SCREEN_FXML_PATH);
        this.controller = null;
        this.newGameButton.setOnAction((e -> this.controller.startGame()));
        this.quitButton.setOnAction((e -> this.controller.quitGame()));
    }



    public void setController(TitleScreenController controller) {
        this.controller = controller;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadThreeRandomBugemonSprites();
    }

    private void loadThreeRandomBugemonSprites() {
        try {
            URL resourcePath = getClass().getResource(Config.BUGEMON_SPRITES_PATH);

            List<Bugemon> bugemons = SpriteUtils.getRandomBugemons(resourcePath, 3);

            setImageFromBugemon(randomBugemonImage1, bugemons.get(0));
            setImageFromBugemon(randomBugemonImage2, bugemons.get(1));
            setImageFromBugemon(randomBugemonImage3, bugemons.get(2));
        } catch (Exception e) {
            System.out.println("Error loading random Bugemon images: " + e.getMessage());
        }
    }

    private void setImageFromBugemon(ImageView imageView, Bugemon bugemon) {
        try {
            Image image = new Image(bugemon.getImagePath());
            imageView.setImage(image);
        } catch (Exception e) {
            System.out.println("Error setting image for " + bugemon.getImagePath() + ": " + e.getMessage());
        }
    }

    @FXML
    void testAction() {
        System.out.println("Hello, world!");
    }

    private void onNewGameClicked(){

    }

    private void onQuitClicked(){

    }


    @Override
    protected String getTitle() {
        return "";
    }
}
