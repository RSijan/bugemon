package ulb.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import ulb.config.Config;
import ulb.utils.SpriteUtils;
import ulb.models.bugemon.Bugemon;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class TitleScreen implements Initializable {

    @FXML
    private ImageView randomBugemonImage1;

    @FXML
    private ImageView randomBugemonImage2;

    @FXML
    private ImageView randomBugemonImage3;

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

    @FXML
    void quit() {
        Platform.exit();
        System.exit(0);
    }
}
