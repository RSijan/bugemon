package ulb.views.combat;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import java.io.IOException;

import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.TextArea;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.ScrollPane;
import javafx.util.Duration;
import ulb.models.DamageCalculator;
import ulb.models.GameObject;

import java.util.Map;

import ulb.controllers.combat.ControlledCombatController;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.combat.CombatStep;
import ulb.models.combat.StepType;
import ulb.views.View;
import ulb.config.Config;

import java.util.List;

public class ControlledCombatFXMLController extends View {
    @FXML
    private ImageView playerSprite;
    @FXML
    private Label playerNameLabel;
    @FXML
    private ImageView playerTypeIcon;

    @FXML
    private ProgressBar playerHpBar;
    @FXML
    private Label playerHpLabel;

    @FXML
    private ImageView enemySprite;
    @FXML
    private Label enemyNameLabel;
    @FXML
    private ImageView enemyTypeIcon;
    @FXML
    private ProgressBar enemyHpBar;
    @FXML
    private Label enemyHpLabel;

    @FXML
    private TextArea combatLogArea;
    @FXML
    private GridPane mainMenu;

    @FXML
    private GridPane attackMenu;
    @FXML
    private Button btnAtk1;
    @FXML
    private Button btnAtk2;
    @FXML
    private Button btnAtk3;
    @FXML
    private Label effectivenessLabel;

    @FXML
    private GridPane switchMenu;
    @FXML
    private Button btnSwitch1;
    @FXML
    private Button btnSwitch2;
    @FXML
    private Button btnSwitch3;
    @FXML
    private Button btnSwitch4;
    @FXML
    private Button btnSwitch5;
    @FXML
    private Button btnSwitch6;

    @FXML
    private VBox itemMenu;
    @FXML
    private VBox itemContainer;
    @FXML
    private Button useItemButton;
    private GameObject selectedItem = null;
    private javafx.scene.layout.HBox selectedRow = null;

    private ControlledCombatController controller;
    private boolean isProcessingSteps = false;

    public ControlledCombatFXMLController() throws IOException {
        super(Config.CONTROLLED_COMBAT_FXML_PATH);
        this.controller = null;
    }

    public void setController(ControlledCombatController controller) {
        this.controller = controller;
    }

    @Override
    protected String getTitle() {
        return "Combat Contrôlé";
    }

    public void initializeUI() {
        reset();
        updateUI();
        processNextStepWithDelay();
    }

    private void reset() {
        playerNameLabel.setText("");
        playerHpBar.setProgress(0.0);
        playerHpLabel.setText("");
        playerSprite.setImage(null);

        enemyNameLabel.setText("");
        enemyHpBar.setProgress(0.0);
        enemyHpLabel.setText("");
        enemySprite.setImage(null);

        combatLogArea.clear();
        mainMenu.setVisible(true);
        attackMenu.setVisible(false);
        switchMenu.setVisible(false);
        itemMenu.setVisible(false);
        isProcessingSteps = false;
    }

    public void updateUI() {
        updateSide(controller.getActivePlayerBugemon(), playerNameLabel, playerHpBar, playerHpLabel, playerSprite, playerTypeIcon);
        updateSide(controller.getActiveEnemyBugemon(), enemyNameLabel, enemyHpBar, enemyHpLabel, enemySprite, enemyTypeIcon);
    }

    private void updateSide(Bugemon b, Label name, ProgressBar hpBar, Label hpLabel, ImageView sprite, ImageView typeIcon) {
        if (b != null) {
            name.setText(b.getName());
            hpBar.setProgress((double) b.getCurrentHP() / b.getMaxHP());
            hpLabel.setText("HP: " + Integer.toString(b.getCurrentHP()) + "/" + Integer.toString(b.getMaxHP()));
            if (b.getImagePath() != null && !b.getImagePath().isEmpty()) {
                sprite.setImage(new Image(b.getImagePath()));
            } else {
                sprite.setImage(null);
            }
            String typePath = getTypeImagePath(b.getType());
            if (typePath != null) {
                typeIcon.setImage(new Image(getClass().getResource(typePath).toExternalForm()));
            } else {
                typeIcon.setImage(null);
            }

        } else {
            name.setText("Aucun Bugémon actif");
            hpBar.setProgress(0.0);
            hpLabel.setText("HP: 0/0");
            sprite.setImage(null);
            typeIcon.setImage(null);
        }
    }

    /**
     * Returns the path of the image corresponding to the Bugémon's type.
     */
    private String getTypeImagePath(Type type) {
        if (type == null) return null;

        switch (type) {
            case PYRO:
                return "/ulb/assets/png/typeImages/Pyro.png";
            case FLORA:
                return "/ulb/assets/png/typeImages/Flora.png";
            case AQUA:
                return "/ulb/assets/png/typeImages/Aqua.png";
            case LITHO:
                return "/ulb/assets/png/typeImages/Litho.png";
            default:
                return null;
        }
    }

    private void setAttackButton(Button button, Attack attack) {
        if (attack == null) {
            button.setVisible(false);
            return;
        }

        button.setText(attack.getName());

        String typePath = getTypeImagePath(attack.getType());
        if (typePath != null) {
            Image img = new Image(getClass().getResource(typePath).toExternalForm());
            ImageView icon = new ImageView(img);
            icon.setFitWidth(16);
            icon.setFitHeight(16);
            button.setGraphic(icon);
        }

        button.setVisible(true);
    }


    private void processNextStepWithDelay() {
        if (isProcessingSteps) return;
        isProcessingSteps = true;
        hideAllMenus();

        Timeline timeline = new Timeline();
        timeline.setCycleCount(Timeline.INDEFINITE);

        KeyFrame keyFrame = new KeyFrame(Duration.seconds(0.5), event -> {
            CombatStep step = controller.getNextStep();
            if (step != null) {
                combatLogArea.appendText(step.getMessage() + "\n");
                updateUI();

                if (step.getStepType() == StepType.END) {
                    timeline.stop();
                    combatLogArea.appendText("Combat terminé ! " + step.getMessage() + "\n");
                    try {
                        controller.endCombat();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } else {
                timeline.stop();
                isProcessingSteps = false;
                if (controller.isForcedSwitch()) {
                    onSwitchBugemonClicked();
                } else if (!controller.isCombatFinished()) {
                    onBackClicked();
                }
            }
        });

        timeline.getKeyFrames().add(keyFrame);
        timeline.play();
    }

    private void showEffectiveness(Attack attack) {
        if (attack == null) {
            effectivenessLabel.setText("");
            return;
        }

        Bugemon enemy = controller.getActiveEnemyBugemon();
        if (enemy == null) {
            effectivenessLabel.setText("");
            return;
        }

        DamageCalculator calc = new DamageCalculator(controller.getActivePlayerBugemon(), enemy, attack);
        float multiplier = calc.getMultiplier();

        if (multiplier == 1.5f) {
            effectivenessLabel.setText("Cette attaque est super efficace !");
            effectivenessLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold; -fx-font-size: 16px;");
        } else if (multiplier == 0.75f) {
            effectivenessLabel.setText("Ce n'est pas très efficace...");
            effectivenessLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold; -fx-font-size: 16px;");
        } else {
            effectivenessLabel.setText("...");
            effectivenessLabel.setStyle("-fx-text-fill: grey; -fx-font-weight: bold; -fx-font-size: 16px;");
        }

    }

    private void setupAttackHover() {
        Button[] buttons = {btnAtk1, btnAtk2, btnAtk3};

        for (Button btn : buttons) {
            btn.setOnMouseEntered(e -> {
                Attack atk = getAttackForButton(btn);
                showEffectiveness(atk);
            });

            btn.setOnMouseExited(e -> effectivenessLabel.setText(""));
        }
    }

    // Fonction utilitaire pour retrouver l’attaque correspondant à un bouton
    private Attack getAttackForButton(Button btn) {
        Bugemon active = controller.getActivePlayerBugemon();
        if (active == null) return null;
        List<Attack> moves = active.getMoveSet();
        if (btn == btnAtk1 && moves.size() > 0) return moves.get(0);
        if (btn == btnAtk2 && moves.size() > 1) return moves.get(1);
        if (btn == btnAtk3 && moves.size() > 2) return moves.get(2);
        return null;
    }

    @FXML
    public void onAttackClicked() {
        if (isProcessingSteps) return;
        mainMenu.setVisible(false);
        Bugemon activeBugemon = controller.getActivePlayerBugemon();
        List<Attack> moveSet = activeBugemon.getMoveSet();

        // Button 1
        if (moveSet.size() > 0) {
            setAttackButton(btnAtk1, moveSet.get(0));
        } else {
            btnAtk1.setVisible(false);
        }

        // Button 2
        if (moveSet.size() > 1) {
            setAttackButton(btnAtk2, moveSet.get(1));
        } else {
            btnAtk2.setVisible(false);
        }

        // Button 3
        if (moveSet.size() > 2) {
            setAttackButton(btnAtk3, moveSet.get(2));
        } else {
            btnAtk3.setVisible(false);
        }

        attackMenu.setVisible(true);

        setupAttackHover();
    }

    @FXML
    public void onItemClicked() {
        if (isProcessingSteps) return;
        mainMenu.setVisible(false);
        itemContainer.getChildren().clear();
        useItemButton.setVisible(false);
        selectedItem = null;
        selectedRow = null;

        Map<GameObject, Integer> inventoryMap = controller.getPlayerInventory().getInventory();

        String defaultStyle = "-fx-border-color: #ccc; -fx-border-width: 0 0 1 0; -fx-padding: 5; -fx-cursor: hand; -fx-background-color: transparent;";
        String selectedStyle = "-fx-border-color: #4a86b8; -fx-border-width: 2; -fx-padding: 4; -fx-cursor: hand; -fx-background-color: #e6f2ff;";

        if (inventoryMap != null && !inventoryMap.isEmpty()) {
            for (Map.Entry<GameObject, Integer> entry : inventoryMap.entrySet()) {
                GameObject item = entry.getKey();
                int quantity = entry.getValue();

                HBox row = new HBox(15);
                row.setStyle(defaultStyle);
                row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

                ImageView icon = new ImageView(new Image(item.getSpritePath()));
                icon.setFitWidth(40);
                icon.setFitHeight(40);

                Label nameLabel = new Label(item.getName() + " (x" + quantity + ")");
                nameLabel.setStyle("-fx-font-size: 14px;");

                row.getChildren().addAll(icon, nameLabel);

                row.setOnMouseClicked(e -> {
                    if (selectedRow != null) {
                        selectedRow.setStyle(defaultStyle);
                    }

                    selectedRow = row;
                    selectedRow.setStyle(selectedStyle);

                    selectedItem = item;
                    useItemButton.setVisible(true);
                    useItemButton.setText("Utiliser " + item.getName());
                });

                itemContainer.getChildren().add(row);
            }
        } else {
            itemContainer.getChildren().add(new Label("Votre inventaire est vide"));
        }

        itemMenu.setVisible(true);
    }

    @FXML
    public void onUseItemClicked() throws Exception {
        if (selectedItem != null) {
            onBackClicked();

            if (controller != null) {
                controller.useItem(selectedItem, this.controller.getActivePlayerBugemon());
                processNextStepWithDelay();
            }
        }
    }

    @FXML
    public void onSwitchBugemonClicked() {
        if (isProcessingSteps && !controller.isForcedSwitch()) return;
        mainMenu.setVisible(false);
        List<Bugemon> bugemons = controller.getPlayerTeamBugemon();
        if (bugemons.size() > 0) {
            btnSwitch1.setText(bugemons.get(0).getName());
            btnSwitch1.setVisible(true);
        } else {
            btnSwitch1.setVisible(false);
        }

        if (bugemons.size() > 1) {
            btnSwitch2.setText(bugemons.get(1).getName());
            btnSwitch2.setVisible(true);
        } else {
            btnSwitch2.setVisible(false);
        }

        if (bugemons.size() > 2) {
            btnSwitch3.setText(bugemons.get(2).getName());
            btnSwitch3.setVisible(true);
        } else {
            btnSwitch3.setVisible(false);
        }

        if (bugemons.size() > 3) {
            btnSwitch4.setText(bugemons.get(3).getName());
            btnSwitch4.setVisible(true);
        } else {
            btnSwitch4.setVisible(false);
        }

        if (bugemons.size() > 4) {
            btnSwitch5.setText(bugemons.get(4).getName());
            btnSwitch5.setVisible(true);
        } else {
            btnSwitch5.setVisible(false);
        }

        if (bugemons.size() > 5) {
            btnSwitch6.setText(bugemons.get(5).getName());
            btnSwitch6.setVisible(true);
        } else {
            btnSwitch6.setVisible(false);
        }

        switchMenu.setVisible(true);

    }

    @FXML
    public void onFleeClicked() throws Exception {
        if (isProcessingSteps) return;
        controller.endCombat();
    }

    @FXML
    public void onAttackButtonClicked(ActionEvent event) throws Exception {
        Button clickedButton = (Button) event.getSource();

        Bugemon activeBugemon = controller.getActivePlayerBugemon();
        List<Attack> moveSet = activeBugemon.getMoveSet();

        Attack selectedAttack = null;
        if (clickedButton == btnAtk1) {
            selectedAttack = moveSet.get(0);
        } else if (clickedButton == btnAtk2) {
            selectedAttack = moveSet.get(1);
        } else if (clickedButton == btnAtk3) {
            selectedAttack = moveSet.get(2);
        }

        if (selectedAttack != null) {
            onBackClicked();
            controller.executeAttack(selectedAttack);
            processNextStepWithDelay();
        }
    }

    @FXML
    public void onBackClicked() {
        attackMenu.setVisible(false);
        switchMenu.setVisible(false);
        mainMenu.setVisible(true);
        itemMenu.setVisible(false);
    }

    private void hideAllMenus() {
        attackMenu.setVisible(false);
        mainMenu.setVisible(false);
        itemMenu.setVisible(false);
        switchMenu.setVisible(false);
    }

    public void onSwitchButtonClicked(ActionEvent actionEvent) throws Exception {
        Button clickedButton = (Button) actionEvent.getSource();
        List<Bugemon> bugemons = controller.getPlayerTeamBugemon();
        Bugemon selectedBugemon = null;
        if (clickedButton == btnSwitch1) {
            selectedBugemon = bugemons.get(0);
        } else if (clickedButton == btnSwitch2) {
            selectedBugemon = bugemons.get(1);
        } else if (clickedButton == btnSwitch3) {
            selectedBugemon = bugemons.get(2);
        } else if (clickedButton == btnSwitch4) {
            selectedBugemon = bugemons.get(3);
        } else if (clickedButton == btnSwitch5) {
            selectedBugemon = bugemons.get(4);
        } else if (clickedButton == btnSwitch6) {
            selectedBugemon = bugemons.get(5);
        }

        if (selectedBugemon != null && selectedBugemon.isAlive()) {
            onBackClicked();
            controller.executeSwitch(selectedBugemon);
            processNextStepWithDelay();
        }
    }
}
