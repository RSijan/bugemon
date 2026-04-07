package ulb.views;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import ulb.config.Config;
import ulb.utils.Log;
import ulb.utils.SpriteUtils;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;


public class TitleScreenView extends View implements Initializable {
    private static final Log LOG = new Log(TitleScreenView.class);
    private Listener listener;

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

    public TitleScreenView() throws IOException {
        super(Config.TITLE_SCREEN_FXML_PATH);
        this.listener = null;
        this.newGameButton.setOnAction((e -> this.listener.selectTeam()));
        this.addBugemonButton.setOnAction((e -> this.listener.addBugemon()));
        this.quitButton.setOnAction((e -> this.listener.quitGame()));
    }

    private void loadThreeRandomBugemonSprites() {
        try {
            URL resourcePath = getClass().getResource(Config.BUGEMON_SPRITES_PATH);
            SpriteUtils spriteUtils = new SpriteUtils();
            List<String> bugemons = spriteUtils.getRandomBugemonsSprites(resourcePath, 3);
            setImageFromBugemon(randomBugemonImage1, bugemons.get(0));
            setImageFromBugemon(randomBugemonImage2, bugemons.get(1));
            setImageFromBugemon(randomBugemonImage3, bugemons.get(2));
        } catch (Exception e) {
            LOG.error("Error loading random Bugemon images", e);
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadThreeRandomBugemonSprites();
    }

    @Override
    protected String getTitle() {
        return "Bugémon : Menu Principal";
    }

    private void setImageFromBugemon(ImageView imageView, String imagePath) {
        try {
            Image image = new Image(imagePath);
            imageView.setImage(image);
        } catch (Exception e) {
            LOG.error("Error setting image for " + imagePath, e);
        }
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public interface Listener {

        void selectTeam();
        void quitGame();
        void addBugemon();
    }
}
