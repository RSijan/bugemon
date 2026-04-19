package ulb.views.combat;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import ulb.config.Config;
import ulb.models.gameobject.GameObject;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.combat.CombatStep;
import ulb.models.combat.StepType;
import ulb.views.View;
import ulb.views.combat.components.SwitchMenu;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * Main view for the combat screen
 */
public class CombatView extends View implements Initializable {
    private static final String ROW_DEFAULT_STYLE = "-fx-border-color:#ccc;-fx-border-width:0 0 1 0;" +
            "-fx-padding:5;-fx-cursor:hand;-fx-background-color:transparent;";
    private static final String ROW_SELECTED_STYLE = "-fx-border-color:#4a86b8;-fx-border-width:2;" +
            "-fx-padding:4;-fx-cursor:hand;-fx-background-color:#e6f2ff;";
    // ── Player FXML nodes ──────────────────────────────────────────────────────
    @FXML
    @SuppressWarnings("unused")
    private ImageView playerSprite;
    @FXML
    @SuppressWarnings("unused")
    private Label playerNameLabel;
    @FXML
    @SuppressWarnings("unused")
    private ImageView playerTypeIcon;
    @FXML
    @SuppressWarnings("unused")
    private ProgressBar playerHpBar;
    @FXML
    @SuppressWarnings("unused")
    private Label playerHpLabel;
    // ── Enemy FXML nodes ───────────────────────────────────────────────────────
    @FXML
    @SuppressWarnings("unused")
    private ImageView enemySprite;
    @FXML
    @SuppressWarnings("unused")
    private Label enemyNameLabel;
    @FXML
    @SuppressWarnings("unused")
    private ImageView enemyTypeIcon;
    @FXML
    @SuppressWarnings("unused")
    private ProgressBar enemyHpBar;
    @FXML
    @SuppressWarnings("unused")
    private Label enemyHpLabel;
    // ── Menus & log ────────────────────────────────────────────────────────────
    @FXML
    @SuppressWarnings("unused")
    private TextArea combatLogArea;
    @FXML
    @SuppressWarnings("unused")
    private GridPane mainMenu;
    @FXML
    @SuppressWarnings("unused")
    private GridPane attackMenu;
    @FXML
    @SuppressWarnings("unused")
    private Button btnAtk1;
    @FXML
    @SuppressWarnings("unused")
    private Button btnAtk2;
    @FXML
    @SuppressWarnings("unused")
    private Button btnAtk3;
    @FXML
    @SuppressWarnings("unused")
    private Label effectivenessLabel;
    @FXML
    @SuppressWarnings("unused")
    private GridPane switchMenuPane;
    @FXML
    @SuppressWarnings("unused")
    private Button btnSwitch1;
    @FXML
    @SuppressWarnings("unused")
    private Button btnSwitch2;
    @FXML
    @SuppressWarnings("unused")
    private Button btnSwitch3;
    @FXML
    @SuppressWarnings("unused")
    private Button btnSwitch4;
    @FXML
    @SuppressWarnings("unused")
    private Button btnSwitch5;
    @FXML
    @SuppressWarnings("unused")
    private Button btnSwitch6;
    @FXML
    @SuppressWarnings("unused")
    private VBox itemMenu;
    @FXML
    @SuppressWarnings("unused")
    private VBox itemContainer;
    @FXML
    @SuppressWarnings("unused")
    private Button useItemButton;
    // ── Internal state ───────────────────────────────────────────────────────────
    private Listener listener;
    private SwitchMenu switchMenu;
    private List<Button> attackButtons;
    private List<Button> switchButtons;
    private BugemonUI playerUI;
    private BugemonUI enemyUI;
    private GameObject selectedItem;
    private HBox selectedRow;
    private boolean isProcessingSteps;

    /**
     * Loads the FXML layout.
     */
    public CombatView() throws IOException {
        super(Config.COMBAT_FXML_PATH);
    }

    /**
     * Injects the controller; must be called before {@link #initializeUI()}.
     */
    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /**
     * Returns the window title displayed for this view.
     */
    @Override
    protected String getTitle() {
        return "Combat Contrôlé";
    }

    /**
     * Builds UI groups and button lists after FXML injection.
     */
    @FXML
    @SuppressWarnings("unused")
    public void initialize(URL url, ResourceBundle resourceBundle) {
        playerUI = new BugemonUI(playerNameLabel, playerHpBar, playerHpLabel, playerSprite, playerTypeIcon);
        enemyUI  = new BugemonUI(enemyNameLabel, enemyHpBar, enemyHpLabel, enemySprite, enemyTypeIcon);

        attackButtons = List.of(btnAtk1, btnAtk2, btnAtk3);
        switchButtons = List.of(btnSwitch1, btnSwitch2, btnSwitch3, btnSwitch4, btnSwitch5, btnSwitch6);

        switchMenu = new SwitchMenu(switchMenuPane, switchButtons);
    }

    /**
     * Resets the screen and starts animating the first combat steps.
     */
    public void initializeUI() {
        reset();
        updateUI();
        processNextStepWithDelay();
    }

    // ── FXML lifecycle ─────────────────────────────────────────────────────────

    /**
     * Refreshes both sides of the combat display from the current game state.
     */
    public void updateUI() {
        updateSide(listener.getActivePlayerBugemon(), playerUI);
        updateSide(listener.getActiveEnemyBugemon(), enemyUI);
    }

    // ── Public API ─────────────────────────────────────────────────────────────

    /**
     * Restores the combat screen to its default idle state.
     */
    private void reset() {
        clearUI(playerUI);
        clearUI(enemyUI);
        combatLogArea.clear();
        showMainMenu();
        isProcessingSteps = false;
    }

    /**
     * Clears the combat display for one side, used both for initial reset and to
     */
    private void clearUI(final BugemonUI ui) {
        ui.nameLabel().setText("");
        ui.hpBar().setProgress(0.0);
        ui.hpLabel().setText("");
        ui.sprite().setImage(null);
        ui.typeIcon().setImage(null);
    }

    // ── Reset & update helpers ─────────────────────────────────────────────────

    /**
     * Updates one side of the UI depending on whether a Bugémon is active.
     */
    private void updateSide(final Bugemon bugemon, final BugemonUI ui) {
        if (bugemon != null)
            updateActiveSide(bugemon, ui);
        else
            showInactiveSide(ui);
    }

    /**
     * Fills UI fields for an active Bugémon.
     */
    private void updateActiveSide(final Bugemon b, final BugemonUI ui) {
        ui.nameLabel().setText(b.getName() + " (Lv. " + b.getLevel() + ") ");
        ui.hpBar().setProgress((double) b.getCurrentHP() / b.getMaxHP());
        ui.hpLabel().setText("HP: " + b.getCurrentHP() + "/" + b.getMaxHP());
        updateSprite(b.getImagePath(), ui.sprite());
        updateTypeIcon(b.getType(), ui.typeIcon());
    }

    /**
     * Updates a sprite image from a direct image path.
     */
    private void updateSprite(String path, ImageView sprite) {
        sprite.setImage(path != null && !path.isEmpty() ? new Image(path) : null);
    }

    /**
     * Updates the type icon for a Bugémon or attack type.
     */
    private void updateTypeIcon(Type type, ImageView typeIcon) {
        String path = getTypeImagePath(type);
        typeIcon.setImage(path != null
                ? new Image(getClass().getResource(path).toExternalForm())
                : null);
    }

    /**
     * Displays placeholder values when no Bugémon is active on that side.
     */
    private void showInactiveSide(BugemonUI ui) {
        ui.nameLabel().setText("Aucun Bugémon actif");
        ui.hpBar().setProgress(0.0);
        ui.hpLabel().setText("HP: 0/0");
        ui.sprite().setImage(null);
        ui.typeIcon().setImage(null);
    }

    /**
     * Returns the classpath image path for {@code type}, or {@code null} if
     * unknown.
     */
    private String getTypeImagePath(final Type type) {
        if (type == null)
            return null;
        return switch (type) {
            case PYRO -> Config.TYPE_PYRO_PATH;
            case FLORA -> Config.TYPE_FLORA_PATH;
            case AQUA -> Config.TYPE_AQUA_PATH;
            case LITHO -> Config.TYPE_LITHO_PATH;
            default -> null;
        };
    }

    /**
     * Configures {@code button} for {@code attack}, or hides it if {@code null}.
     */
    private void setAttackButton(Button button, final Attack attack) {
        if (attack == null) {
            button.setVisible(false);
            return;
        }
        button.setText(attack.getName());
        applyTypeIcon(button, attack.getType());
        button.setVisible(true);

        Tooltip attackTooltip = new Tooltip(buildAttackTooltipText(attack));
        attackTooltip.setStyle("-fx-font-size: 12px; -fx-background-color: rgba(30, 30, 30, 0.9); -fx-text-fill: white; -fx-padding: 10px;");
        attackTooltip.setShowDelay(Duration.millis(200));
        button.setTooltip(attackTooltip);
    }

    /**
     * Adds a small type icon to an attack button when available.
     */
    private void applyTypeIcon(Button button, final Type type) {
        String path = getTypeImagePath(type);
        if (path == null) return;
        ImageView icon = new ImageView(new Image(getClass().getResource(path).toExternalForm()));
        icon.setFitWidth(16);
        icon.setFitHeight(16);
        button.setGraphic(icon);
    }

    // ── Attack helpers ─────────────────────────────────────────────────────────

    /**
     * Wires hover handlers that display effectiveness hints for each attack button.
     */
    private void setupAttackHover() {
        final List<Attack> attacks = listener.getPlayerAttacks();
        for (int i = 0; i < attackButtons.size(); i++) {
            Button btn = attackButtons.get(i);
            Attack atk = i < attacks.size() ? attacks.get(i) : null;
            btn.setOnMouseEntered(e -> showEffectiveness(atk));
            btn.setOnMouseExited(e -> effectivenessLabel.setText(""));
        }
    }

    /**
     * Displays a type-effectiveness hint for {@code attack} against the current
     * enemy.
     */
    private void showEffectiveness(final Attack attack) {
        if (attack == null) {
            effectivenessLabel.setText("");
            return;
        }

        final Bugemon enemy = listener.getActiveEnemyBugemon();
        if (enemy == null) {
            effectivenessLabel.setText("");
            return;
        }

        final float multiplier = attack.effectivenessAgainst(enemy);
        applyEffectivenessStyle(multiplier);
    }

    /**
     * Sets hint text and color based on type effectiveness multiplier.
     */
    private void applyEffectivenessStyle(final float multiplier) {
        if (multiplier == 1.5f) {
            effectivenessLabel.setText("Cette attaque est super efficace !");
            effectivenessLabel.setStyle("-fx-text-fill:green;-fx-font-weight:bold;-fx-font-size:16px;");
        } else if (multiplier == 0.75f) {
            effectivenessLabel.setText("Ce n'est pas très efficace...");
            effectivenessLabel.setStyle("-fx-text-fill:red;-fx-font-weight:bold;-fx-font-size:16px;");
        } else {
            effectivenessLabel.setText("...");
            effectivenessLabel.setStyle("-fx-text-fill:grey;-fx-font-weight:bold;-fx-font-size:16px;");
        }
    }

    /**
     * Starts a timed loop that processes and displays combat steps one by one.
     */
    private void processNextStepWithDelay() {
        if (isProcessingSteps)
            return;
        isProcessingSteps = true;
        hideAllMenus();
        Timeline timeline = new Timeline();
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.getKeyFrames().add(
                new KeyFrame(Duration.seconds(0.5), e -> processSingleStep(timeline)));
        timeline.play();
    }

    /**
     * Processes one queued combat step, or finishes the step loop.
     */
    private void processSingleStep(Timeline timeline) {
        CombatStep step = listener.getNextStep();
        if (step != null)
            handleStep(step, timeline);
        else
            handleNoMoreSteps(timeline);
    }

    // ── Step processing ────────────────────────────────────────────────────────

    /**
     * Renders a combat step in the log and handles end-of-combat steps.
     */
    private void handleStep(CombatStep step, Timeline timeline) {
        combatLogArea.appendText(step.getMessage() + "\n");
        updateUI();
        if (step.getStepType() == StepType.END)
            handleCombatEnd(step, timeline);
    }

    /**
     * Stops the timeline and triggers combat cleanup in the controller.
     */
    private void handleCombatEnd(CombatStep step, Timeline timeline) {
        timeline.stop();
        combatLogArea.appendText("Combat terminé ! " + step.getMessage() + "\n");
        listener.endCombat();
    }

    /**
     * Restores player controls after all queued steps have been processed.
     */
    private void handleNoMoreSteps(Timeline timeline) {
        timeline.stop();
        isProcessingSteps = false;
        if (listener.isForcedSwitch())
            onSwitchBugemonClicked();
        else if (!listener.isCombatFinished())
            showMainMenu();
    }

    /**
     * Shows the main action menu and hides submenus.
     */
    private void showMainMenu() {
        attackMenu.setVisible(false);
        switchMenuPane.setVisible(false);
        itemMenu.setVisible(false);
        mainMenu.setVisible(true);
    }

    /**
     * Hides every combat menu panel.
     */
    private void hideAllMenus() {
        mainMenu.setVisible(false);
        attackMenu.setVisible(false);
        itemMenu.setVisible(false);
        switchMenuPane.setVisible(false);
    }

    // ── Menu helpers ───────────────────────────────────────────────────────────

    /**
     * Clears selection state before showing inventory items.
     */
    private void initItemMenu() {
        itemContainer.getChildren().clear();
        useItemButton.setVisible(false);
        selectedItem = null;
        selectedRow = null;
    }

    /**
     * Populates the item list from the inventory map.
     */
    private void populateInventory(Map<GameObject, Integer> items) {
        if (items == null || items.isEmpty()) {
            itemContainer.getChildren().add(new Label("Votre inventaire est vide"));
            return;
        }
        items.forEach((item, qty) -> itemContainer.getChildren().add(buildInventoryRow(item, qty)));
    }

    // ── Inventory helpers ──────────────────────────────────────────────────────

    /**
     * Builds a selectable row for one inventory slot.
     */
    private HBox buildInventoryRow(GameObject item, int quantity) {
        HBox row = new HBox(15);
        row.setStyle(ROW_DEFAULT_STYLE);
        row.setAlignment(Pos.CENTER_LEFT);
        ImageView icon = new ImageView(new Image(item.getSpritePath()));
        icon.setFitWidth(40);
        icon.setFitHeight(40);
        Label nameLabel = new Label(item.getName() + " (x" + quantity + ")");
        nameLabel.setStyle("-fx-font-size:14px;");
        row.getChildren().addAll(icon, nameLabel);
        row.setOnMouseClicked(e -> selectItem(row, item));

        Tooltip itemTooltip = new Tooltip(buildItemTooltipText(item));
        itemTooltip.setStyle("-fx-font-size: 13px; -fx-background-color: rgba(20, 20, 20, 0.95); -fx-text-fill: white; -fx-padding: 10px;");
        itemTooltip.setShowDelay(Duration.millis(150));
        itemTooltip.setWrapText(true);
        itemTooltip.setMaxWidth(250);
        Tooltip.install(row, itemTooltip);

        return row;
    }

    /**
     * Marks an inventory row as selected and enables item usage.
     */
    private void selectItem(HBox row, GameObject item) {
        if (selectedRow != null)
            selectedRow.setStyle(ROW_DEFAULT_STYLE);
        selectedRow = row;
        selectedRow.setStyle(ROW_SELECTED_STYLE);
        selectedItem = item;
        useItemButton.setVisible(true);
        useItemButton.setText("Utiliser " + item.getName());
    }

    /**
     * Opens the attack selection menu.
     */
    @FXML
    @SuppressWarnings("unused")
    public void onAttackClicked() {
        if (isProcessingSteps)
            return;
        mainMenu.setVisible(false);
        List<Attack> attacks = listener.getPlayerAttacks();
        for (int i = 0; i < attackButtons.size(); i++) {
            setAttackButton(attackButtons.get(i), i < attacks.size() ? attacks.get(i) : null);
        }
        attackMenu.setVisible(true);
        setupAttackHover();
    }

    /**
     * Opens the item bag menu.
     */
    @FXML
    @SuppressWarnings("unused")
    public void onItemClicked() {
        if (isProcessingSteps)
            return;
        mainMenu.setVisible(false);
        initItemMenu();
        populateInventory(listener.getInventoryMap());
        itemMenu.setVisible(true);
    }

    // ── FXML action handlers ───────────────────────────────────────────────────

    /**
     * Uses the currently selected item on the active player Bugémon.
     */
    @FXML
    @SuppressWarnings("unused")
    public void onUseItemClicked() {
        if (selectedItem == null)
            return;
        onBackClicked();
        listener.executeItem(selectedItem);
        processNextStepWithDelay();
    }

    /**
     * Opens the Bugémon switch menu.
     */
    @FXML
    @SuppressWarnings("unused")
    public void onSwitchBugemonClicked() {
        if (isProcessingSteps && !listener.isForcedSwitch())
            return;
        mainMenu.setVisible(false);
        switchMenu.show(listener.getPlayerTeamNames());
        updateSwitchButtonStates();
    }

    /**
     * Disables switching to the currently active Bugemon.
     */
    private void updateSwitchButtonStates() {
        List<Bugemon> team = listener.getPlayerTeamBugemon();
        Bugemon active = listener.getActivePlayerBugemon();
        for (int i = 0; i < switchButtons.size(); i++) {
            Button button = switchButtons.get(i);
            if (i < team.size()) {
                Bugemon bugemon = team.get(i);
                boolean isActive = bugemon == active;
                boolean isAlive = bugemon.isAlive();
                button.setDisable(isActive);
                if (!isAlive) { // Mark fainted Bugemon with red text and "(KO)" suffix
                    button.setStyle("-fx-text-fill:#b71c1c;-fx-font-weight:bold;");
                    if (!button.getText().endsWith(" (KO)")) {
                        button.setText(button.getText() + " (KO)");
                    }
                } else {
                    button.setStyle("");
                }
            } else {
                button.setDisable(false);
                button.setStyle("");
            }
        }
    }

    /**
     * Ends the combat immediately (flee).
     */
    @FXML
    @SuppressWarnings("unused")
    public void onFleeClicked() {
        if (isProcessingSteps)
            return;
        listener.endCombat();
    }

    /**
     * Executes the attack bound to the clicked button.
     */
    @FXML
    @SuppressWarnings("unused")
    public void onAttackButtonClicked(ActionEvent event) {
        int index = attackButtons.indexOf(event.getSource());
        List<Attack> attacks = listener.getPlayerAttacks();
        if (index < 0 || index >= attacks.size())
            return;
        onBackClicked();
        listener.executeAttack(attacks.get(index));
        processNextStepWithDelay();
    }

    /**
     * Builds the description tooltip for an attack
     */
    private String buildAttackTooltipText(Attack attack) {
        StringBuilder sb = new StringBuilder();
        sb.append(attack.getName()).append(" (Type : ").append(attack.getType()).append(")\n");
        sb.append("--------------------------\n");
        sb.append("Puissance : ").append(attack.getPower()).append("\n");
        sb.append("--------------------------\n");
        sb.append(attack.getDescription());
        return sb.toString();
    }

    /**
     * Builds the description tooltip for an object
     */
    private String buildItemTooltipText(GameObject item) {
        StringBuilder sb = new StringBuilder();
        sb.append(item.getName()).append(" (Catégorie : ").append(item.getCategory()).append(")\n");
        sb.append("--------------------------\n");
        sb.append(item.getDescription());
        return sb.toString();
    }

    /**
     * Returns to the main combat menu.
     */
    @FXML
    @SuppressWarnings("unused")
    public void onBackClicked() {
        showMainMenu();
    }

    /**
     * Switches the active Bugémon to the one bound to the clicked button.
     */
    @FXML
    @SuppressWarnings("unused")
    public void onSwitchButtonClicked(ActionEvent event) {
        int index = switchButtons.indexOf(event.getSource());
        List<Bugemon> team = listener.getPlayerTeamBugemon();
        if (index < 0 || index >= team.size()) return;
        Bugemon active = listener.getActivePlayerBugemon();
        Bugemon selected = team.get(index);
        if (selected == active) return;
        if (!selected.isAlive()) return;
        onBackClicked();
        listener.executeSwitch(selected);
        processNextStepWithDelay();
    }

    public interface Listener {

        Bugemon getActivePlayerBugemon();

        Bugemon getActiveEnemyBugemon();

        List<Attack> getPlayerAttacks();

        CombatStep getNextStep();

        void endCombat();

        boolean isForcedSwitch();

        boolean isCombatFinished();

        Map<GameObject, Integer> getInventoryMap();

        void executeItem(GameObject item);

        List<String> getPlayerTeamNames();

        List<Bugemon> getPlayerTeamBugemon();

        void executeAttack(Attack attack);

        void executeSwitch(Bugemon selected);
    }

    /**
     * Groups the five UI nodes that represent one side of the combat display,
     * eliminating parallel parameter lists across helper methods.
     */
    private record BugemonUI(Label nameLabel, ProgressBar hpBar,
                             Label hpLabel, ImageView sprite, ImageView typeIcon) {
    }
}
