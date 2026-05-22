package ulb.views.combat;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import ulb.config.Config;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.combat.CombatStep;
import ulb.models.gameobject.GameObject;
import ulb.views.View;
import ulb.views.combat.components.AttackMenu;
import ulb.views.combat.components.BugemonDisplay;
import ulb.views.combat.components.InventoryMenu;
import ulb.views.combat.components.SwitchMenu;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * Main view for the combat screen. Coordinates subcomponents for rendering
 * and processing combat interactions.
 */
public class CombatView extends View implements Initializable {
    @FXML private ImageView playerSprite;
    @FXML private Label playerNameLabel;
    @FXML private ImageView playerTypeIcon;
    @FXML private ProgressBar playerHpBar;
    @FXML private Label playerHpLabel;

    @FXML private ImageView enemySprite;
    @FXML private Label enemyNameLabel;
    @FXML private ImageView enemyTypeIcon;
    @FXML private ProgressBar enemyHpBar;
    @FXML private Label enemyHpLabel;

    @FXML private TextArea combatLogArea;
    @FXML private GridPane mainMenu;
    @FXML private GridPane attackMenu;
    @FXML private Button btnAtk1;
    @FXML private Button btnAtk2;
    @FXML private Button btnAtk3;
    @FXML private Label effectivenessLabel;
    @FXML private GridPane switchMenuPane;
    @FXML private Button btnSwitch1;
    @FXML private Button btnSwitch2;
    @FXML private Button btnSwitch3;
    @FXML private Button btnSwitch4;
    @FXML private Button btnSwitch5;
    @FXML private Button btnSwitch6;
    @FXML private VBox itemMenu;
    @FXML private VBox itemContainer;
    @FXML private Button useItemButton;

    private Listener listener;
    private BugemonDisplay playerDisplay;
    private BugemonDisplay enemyDisplay;
    private AttackMenu attackMenuManager;
    private InventoryMenu inventoryMenuManager;
    private SwitchMenu switchMenu;
    private CombatStepProcessor stepProcessor;

    private List<Button> attackButtons;
    private List<Button> switchButtons;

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
    public void initialize(URL url, ResourceBundle resourceBundle) {
        playerDisplay = new BugemonDisplay(playerNameLabel, playerHpBar, playerHpLabel, playerSprite, playerTypeIcon);
        enemyDisplay  = new BugemonDisplay(enemyNameLabel, enemyHpBar, enemyHpLabel, enemySprite, enemyTypeIcon);

        attackButtons = List.of(btnAtk1, btnAtk2, btnAtk3);
        attackMenuManager = new AttackMenu(attackMenu, attackButtons, effectivenessLabel);

        switchButtons = List.of(btnSwitch1, btnSwitch2, btnSwitch3, btnSwitch4, btnSwitch5, btnSwitch6);
        switchMenu = new SwitchMenu(switchMenuPane, switchButtons);

        inventoryMenuManager = new InventoryMenu(itemMenu, itemContainer, useItemButton);
    }

    /**
     * Resets the screen and starts animating the first combat steps.
     */
    public void initializeUI() {
        stepProcessor = new CombatStepProcessor(
                listener, combatLogArea, this::updateUI, this::hideAllMenus, this::onStepsProcessed
        );
        reset();
        updateUI();
        stepProcessor.startProcessing();
    }

    public void resumeProcessing() {
        if (stepProcessor != null) {
            stepProcessor.startProcessing();
        }
    }

    /**
     * Refreshes both sides of the combat display from the current game state.
     */
    public void updateUI() {
        playerDisplay.update(listener.getActivePlayerBugemon());
        enemyDisplay.update(listener.getActiveEnemyBugemon());
    }

    /**
     * Restores the combat screen to its default idle state.
     */
    private void reset() {
        playerDisplay.clear();
        enemyDisplay.clear();
        combatLogArea.clear();
        stepProcessor.reset();
        showMainMenu();
    }

    /**
     * Restores player controls after all queued steps have been processed.
     */
    private void onStepsProcessed() {
        if (listener.isWaitingForOpponent()) {
            showWaitingMenu();
        } else if (listener.isForcedSwitch()) {
            onSwitchBugemonClicked();
        } else if (!listener.isCombatFinished()) {
            showMainMenu();
        }
    }

    /**
     * Shows a waiting state when waiting for network opponent.
     */
    public void showWaitingMenu() {
        hideAllMenus();
        combatLogArea.setText("En attente de l'adversaire...");
    }

    /**
     * Shows the main action menu and hides submenus.
     */
    private void showMainMenu() {
        attackMenuManager.hide();
        switchMenuPane.setVisible(false);
        inventoryMenuManager.hide();
        mainMenu.setVisible(true);
    }

    /**
     * Hides every combat menu panel.
     */
    private void hideAllMenus() {
        mainMenu.setVisible(false);
        attackMenuManager.hide();
        inventoryMenuManager.hide();
        switchMenuPane.setVisible(false);
    }

    /**
     * Opens the attack selection menu.
     */
    @FXML
    public void onAttackClicked() {
        if (stepProcessor.isProcessing()) return;
        mainMenu.setVisible(false);
        attackMenuManager.show(listener.getPlayerAttacks(), listener.getActiveEnemyBugemon(), listener);
    }

    /**
     * Opens the item bag menu.
     */
    @FXML
    public void onItemClicked() {
        if (stepProcessor.isProcessing()) return;
        mainMenu.setVisible(false);
        inventoryMenuManager.show(listener.getInventoryMap());
    }

    /**
     * Uses the currently selected item on the active player Bugémon.
     */
    @FXML
    public void onUseItemClicked() {
        GameObject selectedItem = inventoryMenuManager.getSelectedItem();
        if (selectedItem == null) return;
        hideAllMenus();
        listener.executeItem(selectedItem);
        stepProcessor.startProcessing();
    }

    /**
     * Opens the Bugémon switch menu.
     */
    @FXML
    public void onSwitchBugemonClicked() {
        if (stepProcessor.isProcessing() && !listener.isForcedSwitch()) return;
        mainMenu.setVisible(false);
        switchMenu.show(listener.getPlayerTeamNames());
        updateSwitchButtonStates();
    }

    /**
     * Disables switching to the currently active Bugemon or fainted ones.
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
                if (!isAlive) {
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
    public void onFleeClicked() {
        if (stepProcessor.isProcessing()) return;
        listener.abandonCombat();
    }

    /**
     * Executes the attack bound to the clicked button.
     */
    @FXML
    public void onAttackButtonClicked(ActionEvent event) {
        int index = attackButtons.indexOf(event.getSource());
        List<Attack> attacks = listener.getPlayerAttacks();
        if (index < 0 || index >= attacks.size()) return;
        hideAllMenus();
        listener.executeAttack(attacks.get(index));
        stepProcessor.startProcessing();
    }

    /**
     * Returns to the main combat menu.
     */
    @FXML
    public void onReturnMenuClicked() {
        showMainMenu();
    }

    /**
     * Switches the active Bugémon to the one bound to the clicked button.
     */
    @FXML
    public void onSwitchButtonClicked(ActionEvent event) {
        int index = switchButtons.indexOf(event.getSource());
        List<Bugemon> team = listener.getPlayerTeamBugemon();
        if (index < 0 || index >= team.size()) return;

        Bugemon active = listener.getActivePlayerBugemon();
        Bugemon selected = team.get(index);

        if (selected == active || !selected.isAlive()) return;

        hideAllMenus();
        listener.executeSwitch(selected);
        stepProcessor.startProcessing();
    }

    public interface Listener {
        Bugemon getActivePlayerBugemon();
        Bugemon getActiveEnemyBugemon();
        List<Attack> getPlayerAttacks();
        CombatStep getNextStep();
        void abandonCombat();
        void endCombat();
        boolean isForcedSwitch();
        boolean isCombatFinished();
        boolean isWaitingForOpponent();
        Map<GameObject, Integer> getInventoryMap();
        void executeItem(GameObject item);
        List<String> getPlayerTeamNames();
        List<Bugemon> getPlayerTeamBugemon();
        void executeAttack(Attack attack);
        void executeSwitch(Bugemon selected);
        EffectivenessHint getEffectivenessHint(Attack attack, Bugemon enemy);
    }
}