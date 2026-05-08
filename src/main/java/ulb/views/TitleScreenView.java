package ulb.views;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import ulb.config.Config;
import ulb.models.gameobject.GameObject;
import ulb.utils.Log;
import ulb.utils.SpriteUtils;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 * View responsible for the main menu/title screen of the application.
 * <p>
 * It displays a set of random Bugemon sprites for visual appeal and provides
 * navigation buttons to start a new game, add a new Bugemon to the database,
 * or exit the application.
 * </p>
 */
public class TitleScreenView extends View implements Initializable {
    private static final Log LOG = new Log(TitleScreenView.class);
    private Listener listener;

    @FXML private ImageView randomBugemonImage1;
    @FXML private ImageView randomBugemonImage2;
    @FXML private ImageView randomBugemonImage3;

    @FXML private Button newGameButton;
    @FXML private Button addBugemonButton;
    @FXML private Button skillTreeButton;
    @FXML private Button bugedexButton;
    @FXML private Button playOnlineButton;
    @FXML private Button quitButton;

    @FXML private VBox bonusMenuContainer;
    @FXML private VBox itemsSelectionBox;
    @FXML private Button confirmBonusButton;
    @FXML private Button bonusItemsButton;

    @FXML Button editTeamsButton;

    private List<ComboBox<GameObject>> bonusComboBoxes = new ArrayList<>();

    /**
     * Constructs the title screen view and initializes the menu button actions.
     * <p>
     * Binds the buttons to their respective listener methods for team selection,
     * adding Bugemons, and quitting the game.
     * </p>
     *
     * @throws IOException if the FXML resource for the title screen cannot be loaded.
     */
    public TitleScreenView() throws IOException {
        super(Config.TITLE_SCREEN_FXML_PATH);
        this.listener = null;

        this.newGameButton.setOnAction(e -> this.listener.selectTeam());
        this.addBugemonButton.setOnAction(e -> this.listener.addBugemon());
        this.quitButton.setOnAction(e -> this.listener.quitGame());
        this.editTeamsButton.setOnAction(e -> this.listener.editTeams());
        this.playOnlineButton.setOnAction(e -> this.listener.playOnline()); //todo arranger

        if (this.bugedexButton != null) {
            this.bugedexButton.setOnAction(e -> this.listener.openBugedex());
        }
        this.skillTreeButton.setOnAction(event -> this.listener.accessSkillTree());

        if (this.bonusItemsButton != null) {
            this.bonusItemsButton.setOnAction(e -> toggleBonusMenu());
        }

        if (this.confirmBonusButton != null) {
            this.confirmBonusButton.setOnAction(e -> {
                this.listener.applyBonusChoices();
                showBonusMenu(false);
            });
        }
    }

    /**
     * Fetches three random Bugemon sprites from the resources and populates
     * the menu's background images.
     */
    private void loadThreeRandomBugemonSprites() {
        try {
            URL resourcePath = getClass().getResource(Config.BUGEMON_SPRITES_PATH);
            List<String> bugemons = SpriteUtils.getRandomBugemonsSprites(resourcePath, 3);
            setImageFromBugemon(randomBugemonImage1, bugemons.get(0));
            setImageFromBugemon(randomBugemonImage2, bugemons.get(1));
            setImageFromBugemon(randomBugemonImage3, bugemons.get(2));
        } catch (Exception e) {
            LOG.error("Error loading random Bugemon images", e);
        }
    }

    private void toggleBonusMenu() {
        if (bonusMenuContainer != null) {
            boolean isVisible = bonusMenuContainer.isVisible();
            showBonusMenu(!isVisible);
        }
    }

    public void setTriggerButtonVisible(boolean visible) {
        if (this.bonusItemsButton != null) {
            this.bonusItemsButton.setVisible(visible);
            this.bonusItemsButton.setManaged(visible);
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

    /**
     * Loads an image from a given path and assigns it to an {@link ImageView}.
     *
     * @param imageView the target image view component.
     * @param imagePath the URI or path to the image resource.
     */
    private void setImageFromBugemon(ImageView imageView, String imagePath) {
        try {
            Image image = new Image(imagePath);
            imageView.setImage(image);
        } catch (Exception e) {
            imageView.setImage(SpriteUtils.generatePlaceholderSprite());
            LOG.error("Error setting image for " + imagePath, e);
        }
    }

    public void showBonusMenu(boolean visible) {
        if (this.bonusMenuContainer != null) {
            this.bonusMenuContainer.setVisible(visible);
        }
    }

    public void populateBonusMenu(List<GameObject> healingItems, int quantityToChoose) {
        if (itemsSelectionBox == null) return;

        itemsSelectionBox.getChildren().clear();
        bonusComboBoxes.clear();

        for (int i = 0; i < quantityToChoose; i++) {
            ComboBox<GameObject> cb = new ComboBox<>();
            cb.getItems().addAll(healingItems);

            cb.setCellFactory(param -> new ListCell<GameObject>() {
                @Override
                protected void updateItem(GameObject item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getName());
                }
            });
            cb.setButtonCell(cb.getCellFactory().call(null));
            cb.getSelectionModel().selectFirst();

            bonusComboBoxes.add(cb);
            itemsSelectionBox.getChildren().addAll(new Label("Choix n°" + (i + 1) + " :"), cb);
        }
    }

    public List<GameObject> getSelectedBonusItems() {
        List<GameObject> selected = new ArrayList<>();
        for (ComboBox<GameObject> cb : bonusComboBoxes) {
            if (cb.getValue() != null) {
                selected.add(cb.getValue());
            }
        }
        return selected;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public interface Listener {
        void selectTeam();
        void quitGame();
        void playOnline();
        void editTeams();
        void addBugemon();
        void accessSkillTree();
        void openBugedex();
        void applyBonusChoices();
    }
}
