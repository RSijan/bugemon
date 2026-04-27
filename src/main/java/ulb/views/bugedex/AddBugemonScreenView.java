package ulb.views.bugedex;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.BugemonCreationRequest;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.stream.Stream;

import ulb.config.Config;
import ulb.views.View;

/**
 * View class providing a graphical interface for creating and registering new Bugémons.
 * <p>
 * This class serves as the UI controller for the Bugémon creation screen, managing a
 * complex form that includes text inputs for stats, dropdowns for elemental types
 * and attacks, and a file picker for visual assets. It features real-time validation
 * logic to prevent duplicate attack selection and strictly enforces asset file-path
 * requirements. Through its listener interface, it facilitates the communication
 * between the user's input and the persistence layer managed by the controller.
 * </p>
 */
public class AddBugemonScreenView extends View implements Initializable {

    private Listener listener;
    private boolean isUpdating = false;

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
    private TextField initiativeField;

    @FXML
    private Button spriteField;

    @FXML
    private ComboBox<Attack> attack1ComboBox;

    @FXML
    private ComboBox<Attack> attack2ComboBox;

    @FXML
    private ComboBox<Attack> attack3ComboBox;

    @FXML
    private CheckBox starterCheckBox;

    @FXML
    private Button backButton;

    @FXML
    private Button saveBugemonButton;

    /**
     * Constructor: loads the FXML view and initializes back button and save button actions.
     *
     * @throws IOException if the FXML file cannot be loaded
     */
    public AddBugemonScreenView() throws IOException {
        super(Config.ADD_BUGEMON_FXML_PATH);
        this.listener = null;
        this.backButton.setOnAction((e -> this.listener.showTitleScreen()));
        this.saveBugemonButton.setOnAction((e -> this.handleSave()));
    }

    /**
     * Displays an error alert dialog.
     *
     * @param message the error message to display
     */
    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Displays a success alert dialog.
     *
     * @param message the success message to display
     */
    public void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Resets all input fields to their default state.
     */
    public void resetFields() {
        nameField.clear();
        typeComboBox.setValue(null);
        hpField.clear();
        attackField.clear();
        defenceField.clear();
        initiativeField.clear();
        spriteField.setText("Sprite");
        attack1ComboBox.setValue(null);
        attack2ComboBox.setValue(null);
        attack3ComboBox.setValue(null);
        starterCheckBox.setSelected(false);
    }

    /**
     * Initializes validation to prevent selecting duplicate attacks.
     */
    private void setupAttackValidation() {
        setupComboBox(attack1ComboBox);
        setupComboBox(attack2ComboBox);
        setupComboBox(attack3ComboBox);
    }

    /**
     * Adds a listener to a ComboBox to prevent duplicate attack selection.
     *
     * @param comboBox the ComboBox to apply validation on
     */
    private void setupComboBox(ComboBox<Attack> comboBox) {
        comboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (isUpdating)
                return;
            if (isDuplicate(newVal, comboBox)) {
                isUpdating = true;
                Platform.runLater(() -> {
                    comboBox.setValue(oldVal);
                    isUpdating = false;
                });
            }
        });
    }

    /**
     * Checks if the selected attack is already chosen in another ComboBox.
     *
     * @param selected the selected Attack
     * @param source   the ComboBox where the selection was made
     * @return true if duplicate found, false otherwise
     */
    private boolean isDuplicate(Attack selected, ComboBox<Attack> source) {
        return selected != null && (
                (source != attack1ComboBox && selected.equals(attack1ComboBox.getValue())) ||
                (source != attack2ComboBox && selected.equals(attack2ComboBox.getValue())) ||
                (source != attack3ComboBox && selected.equals(attack3ComboBox.getValue()))
        );
    }

    /**
     * Opens a file chooser to select a sprite image.
     * Ensures the file is located in the png assets folder.
     */
    @FXML
    private void handleChooseSprite() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sprite");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File pngFolder = new File("src/main/resources/ulb/assets/png");
        if (pngFolder.exists()) {
            fileChooser.setInitialDirectory(pngFolder);
        }
        File file = fileChooser.showOpenDialog(null);
        if (file == null)
            return;
        Path filePath = file.toPath().normalize();
        Path pngPath = pngFolder.toPath().toAbsolutePath().normalize();
        Path forbiddenTypeImages = pngPath.resolve("typeImages").normalize();
        Path forbiddenOther = pngPath.resolve("other").normalize();
        if (!filePath.startsWith(pngPath)) {
            showError("Le sprite doit être dans le dossier png");
            return;
        }
        if (filePath.startsWith(forbiddenTypeImages) || filePath.startsWith(forbiddenOther)) {
            showError("Le sprite ne doit pas être dans le dossier png/typeImages ou png/other");
            return;
        }
        Path relativePath = pngPath.relativize(filePath);
        spriteField.setText(Config.BUGEMON_SPRITES_PATH + relativePath.toString().replace("\\", "/"));
    }

    /**
     * Retrieves user input, validates it, and creates a Bugemon via the controller.
     * Displays an error if numeric values are invalid.
     */
    @FXML
    private void handleSave() {
        try {
            String name = nameField.getText().trim();
            Type type = typeComboBox.getValue();
            int hp = Integer.parseInt(hpField.getText());
            int attack = Integer.parseInt(attackField.getText());
            int defense = Integer.parseInt(defenceField.getText());
            int initiative = Integer.parseInt(initiativeField.getText());
            List<Attack> attacks = Stream.of(attack1ComboBox.getValue(), attack2ComboBox.getValue(),
                    attack3ComboBox.getValue()).filter(Objects::nonNull).toList();
            String spritePath = spriteField.getText();
            boolean isStarter = starterCheckBox.isSelected();

            BugemonCreationRequest request = new BugemonCreationRequest(
                    name,
                    type,
                    hp,
                    attack,
                    defense,
                    initiative,
                    attacks,
                    spritePath,
                    isStarter
            );
            listener.createBugemon(request);
        } catch (NumberFormatException e) {
            showError("Valeurs numériques invalides");
        }
    }

    /**
     * @return the window title as a String
     */
    @Override
    protected String getTitle() {
        return "Ajouter un Bugemon";
    }

    /**
     * Initializes UI components after FXML loading.
     *
     * @param url            location used to resolve relative paths
     * @param resourceBundle resources for localization
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        typeComboBox.getItems().addAll(Type.PYRO, Type.LITHO, Type.FLORA, Type.AQUA);
        setupAttackValidation();
        backButton.setOnAction(e -> listener.showTitleScreen());
    }

    /**
     * Sets the controller associated with this view.
     *
     * @param listener the AddBugemonScreenController instance
     */
    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /**
     * Populates all attack ComboBoxes with available attacks.
     *
     * @param attacks list of available Attack objects
     */
    public void setAttacks(List<Attack> attacks) {
        attack1ComboBox.getItems().setAll(attacks);
        attack2ComboBox.getItems().setAll(attacks);
        attack3ComboBox.getItems().setAll(attacks);
    }

    public interface Listener {

        void showTitleScreen();
        void createBugemon(BugemonCreationRequest request);
    }
}
