package ulb.views;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import ulb.controllers.AddBugemonScreenController;
import ulb.models.Type;

import javafx.stage.FileChooser;
import javafx.stage.Stage;
import ulb.models.attack.Attack;

import java.io.File;

import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

import static ulb.config.Config.ADD_BUGEMON_FXML_PATH;


public class AddBugemonScreenView extends View implements Initializable {

    private AddBugemonScreenController controller;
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
    boolean isStarter = starterCheckBox.isSelected();

    @FXML
    private Button backButton;

    @FXML
    private Button saveBugemonButton;


    public AddBugemonScreenView() throws IOException {
        super(ADD_BUGEMON_FXML_PATH);
        this.controller = null;
        this.backButton.setOnAction((e -> this.controller.showTitleScreen()));
        this.saveBugemonButton.setOnAction((e -> {
            this.handleSave();
        }));
    }

    @Override
    protected String getTitle() {
        return "Ajouter un Bugemon";
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        typeComboBox.getItems().addAll(Type.PYRO, Type.LITHO, Type.FLORA, Type.AQUA);
        setupAttackValidation();
        backButton.setOnAction(e -> controller.showTitleScreen());
    }

    public void setController(AddBugemonScreenController controller) {
        this.controller = controller;
    }

    public void setAttacks(List<Attack> attacks) {
        attack1ComboBox.getItems().setAll(attacks);
        attack2ComboBox.getItems().setAll(attacks);
        attack3ComboBox.getItems().setAll(attacks);
    }

    private void setupAttackValidation() {
        setupComboBox(attack1ComboBox);
        setupComboBox(attack2ComboBox);
        setupComboBox(attack3ComboBox);
    }

    private void setupComboBox(ComboBox<Attack> comboBox) {
        comboBox.valueProperty().addListener((obs, oldVal, newVal) -> {

            if (isUpdating) return;

            if (isDuplicate(newVal, comboBox)) {

                isUpdating = true;

                Platform.runLater(() -> {
                    comboBox.setValue(oldVal);
                    isUpdating = false;
                });
            }
        });
    }

    private boolean isDuplicate(Attack selected, ComboBox<Attack> source) {
        if (selected == null) return false;

        if (source != attack1ComboBox && selected.equals(attack1ComboBox.getValue())) return true;
        if (source != attack2ComboBox && selected.equals(attack2ComboBox.getValue())) return true;
        if (source != attack3ComboBox && selected.equals(attack3ComboBox.getValue())) return true;

        return false;
    }

    @FXML
    private void handleChooseSprite() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sprite");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        // Forcer l'ouverture dans le dossier png
        File pngFolder = new File("src/main/resources/ulb/assets/png");
        if (pngFolder.exists()) {
            fileChooser.setInitialDirectory(pngFolder);
        }

        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            // Vérifier que le fichier est bien dans le dossier png
            if (!file.getAbsolutePath().contains("png")) {
                showError("Le sprite doit être dans le dossier png");
                return;
            }
            spriteField.setText("/ulb/assets/png/" + file.getName());
        }
    }

    @FXML
    private void handleSave() {

        try {
            String name = nameField.getText().trim();
            Type type = typeComboBox.getValue();

            int hp = Integer.parseInt(hpField.getText());
            int attack = Integer.parseInt(attackField.getText());
            int defense = Integer.parseInt(defenceField.getText());
            int initiative = Integer.parseInt(initiativeField.getText());

            List<Attack> attacks = Arrays.asList(
                    (Attack) attack1ComboBox.getValue(),
                    (Attack) attack2ComboBox.getValue(),
                    (Attack) attack3ComboBox.getValue()
            ).stream().filter(Objects::nonNull).toList();

            String sprite = spriteField.getText();

            boolean isStarter = starterCheckBox.isSelected();

            controller.createBugemon(
                    name, type, hp, attack, defense, initiative,
                    attacks,
                    sprite, isStarter
            );

        } catch (NumberFormatException e) {
            showError("Valeurs numériques invalides");
        }
    }

    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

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
}

