package ulb.views;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Button;
import ulb.config.Config;
import ulb.controllers.TitleScreenController;
import ulb.models.bugemon.Bugemon;
import ulb.utils.SpriteUtils;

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
    private Button addBugemonButton;

    @FXML
    private Button quitButton;
    @FXML
    private Button rewardTestButton;


    public TitleScreenView() throws IOException {
        super(TITLE_SCREEN_FXML_PATH);
        this.controller = null;
//      uncomment if you need the button to debug the floor reward screen
//      this.rewardTestButton.setOnAction(e -> this.controller.rewardTest());
        this.newGameButton.setOnAction((e -> this.controller.selectTeam()));
        this.addBugemonButton.setOnAction((e -> this.controller.addBugemon())); // TODO ICI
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

            List<String> bugemons = SpriteUtils.getRandomBugemonsSprites(resourcePath, 3);

            setImageFromBugemon(randomBugemonImage1, bugemons.get(0));
            setImageFromBugemon(randomBugemonImage2, bugemons.get(1));
            setImageFromBugemon(randomBugemonImage3, bugemons.get(2));
        } catch (Exception e) {
            System.out.println("Error loading random Bugemon images: " + e.getMessage());
        }
    }

    private void setImageFromBugemon(ImageView imageView, String imagePath) {
        try {
            Image image = new Image(imagePath);
            imageView.setImage(image);
        } catch (Exception e) {
            System.out.println("Error setting image for " + imagePath + ": " + e.getMessage());
        }
    }


    @Override
    protected String getTitle() {
        return "";
    }
}
