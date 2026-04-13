package ulb.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.config.Config;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.services.AttackService;
import ulb.services.BugemonService;
import ulb.services.PlayerBugedexService;
import ulb.views.AddBugemonScreenView;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller responsible for the Bugémon creation interface.
 * <p>
 * This class facilitates the creation of custom Bugémons by providing a
 * bridge between the creation form ({@link AddBugemonScreenView}) and the
 * underlying persistence layer ({@link BugemonService}). It handles complex
 * input validation for names, statistics, types, and movesets to ensure that
 * only valid entities are saved to the game configuration.
 * </p>
 */
@Singleton
public class AddBugemonScreenController extends Controller<AddBugemonScreenView> implements AddBugemonScreenView.Listener {

    private final AttackService attackService;
    private final BugemonService bugemonService;
    private final PlayerBugedexService playerBugedexService;

    /**
     * Constructor: initializes the controller with dependencies and view.
     *
     * @param metaController main controller handling navigation
     * @param attackService  service used to fetch available attacks
     * @param bugemonService service used for bugemon validation and persistence
     * @param playerBugedexService service for managing player bugedex unlocks
     * @throws IOException if the view cannot be loaded
     */
    @Inject
    public AddBugemonScreenController(final IMetaController metaController, final AttackService attackService, final BugemonService bugemonService, final PlayerBugedexService playerBugedexService) throws IOException {
        super(metaController, new AddBugemonScreenView());
        this.attackService = attackService;
        this.bugemonService = bugemonService;
        this.playerBugedexService = playerBugedexService;
        this.view.setListener(this);
    }

    /**
     * Navigates back to the title screen and resets the form.
     */
    public void showTitleScreen() {
        view.resetFields();
        this.metaController.returnTitleScreen();
    }

    /**
     * Creates a new Bugemon after validating all inputs.
     * <p>
     * If the created Bugemon is marked as a starter, it will be immediately
     * unlocked in the player's Bugedex so it appears in team selection without
     * requiring an application restart.
     * </p>
     *
     * @param name       Bugemon name
     * @param type       Bugemon type
     * @param hp         health points
     * @param attack     attack stat
     * @param defence    defense stat
     * @param initiative initiative stat
     * @param attacks    list of selected attacks
     * @param spritePath path to sprite image
     * @param isStarter  whether the Bugemon is a starter
     */
    public void createBugemon(final String name, final Type type, final int hp, final int attack, final int defence, final int initiative, final List<Attack> attacks, final String spritePath, final boolean isStarter) {
        if (!isvalidateName(name))
            return;
        if (!isvalidateType(type))
            return;
        if (!isvalidateStats(hp, attack, defence, initiative))
            return;
        if (!validateAttacks(attacks))
            return;
        if (!isvalidateSprite(spritePath))
            return;
        try {
            bugemonService.saveBugemon(name, type, hp, attack, defence, initiative, attacks, spritePath, isStarter);
            
            // If it's a starter, unlock it immediately so it appears in team selection
            if (isStarter) {
                bugemonService.findMasterEntryByName(name).ifPresent(playerBugedexService::unlockBugemon);
            }
            
            view.showSuccess("Bugemon crée !");
            view.resetFields();
        } catch (Exception e) {
            view.showError("Erreur lors de la sauvegarde : " + e.getMessage());
        }
    }

    /**
     * Checks if a Bugemon with the given name already exists.
     *
     * @param name Bugemon name
     * @return true if it exists, false otherwise
     */
    public boolean bugemonExists(final String name) {
        return bugemonService.existsByName(name);
    }

    /**
     * Validates the Bugemon name.
     *
     * @param name input name
     * @return true if valid, false otherwise
     */
    private boolean isvalidateName(final String name) {
        if (name == null || name.isBlank()) {
            view.showError("Le nom est vide");
            return false;
        }
        if (name.contains(" ")) {
            view.showError("Le nom ne peut pas contenir d'espaces");
            return false;
        }
        if (bugemonExists(name)) {
            view.showError("Ce Bugemon existe déjà");
            return false;
        }
        return true;
    }

    /**
     * Validates the Bugemon type.
     *
     * @param type selected type
     * @return true if valid, false otherwise
     */
    private boolean isvalidateType(final Type type) {
        if (type == null) {
            view.showError("Le type est vide");
            return false;
        }
        return true;
    }

    /**
     * Validates Bugemon stats.
     *
     * @param hp         health points
     * @param attack     attack stat
     * @param defence    defense stat
     * @param initiative initiative stat
     * @return true if all stats are > 0, false otherwise
     */
    private boolean isvalidateStats(final int hp, final int attack, final int defence, final int initiative) {
        if (hp <= 0 || attack <= 0 || defence <= 0 || initiative <= 0) {
            view.showError("Les stats doivent être des entiers supérieurs à 0");
            return false;
        }
        return true;
    }

    /**
     * Validates selected attacks.
     *
     * @param attacks list of attacks
     * @return true if at least one attack is selected
     */
    private boolean validateAttacks(final List<Attack> attacks) {
        if (attacks == null || attacks.isEmpty()) {
            view.showError("Choisis au moins une attaque");
            return false;
        }
        return true;
    }

    /**
     * Validates the sprite path.
     *
     * @param spritePath path to sprite
     * @return true if valid, false otherwise
     */
    private boolean isvalidateSprite(final String spritePath) {
        if (spritePath == null || spritePath.isBlank() || spritePath.equals("Sprite")) {
            view.showError("Le sprite est vide");
            return false;
        }
        return true;
    }

    /**
     * Called after the view is shown.
     * Populates attack ComboBoxes.
     */
    @Override
    public void afterShow() {
        view.setAttacks(this.getAllAttacks());
    }

    /**
     * Retrieves all available attacks from the JSON file.
     *
     * @return list of Attack objects
     */
    public List<Attack> getAllAttacks() {
        final URL url = getClass().getResource(Config.ATTACKS_JSON_PATH);
        return new ArrayList<>(attackService.getAllAttacks(url));
    }
}