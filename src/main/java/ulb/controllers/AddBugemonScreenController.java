package ulb.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.services.AttackService;
import ulb.services.BugemonService;
import ulb.views.AddBugemonScreenView;


import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;


import static ulb.config.Config.ATTACKS_JSON_PATH;

@Singleton
public class AddBugemonScreenController extends Controller<AddBugemonScreenView> implements AddBugemonScreenView.Listener {

    private final AttackService attackService;
    private final BugemonService bugemonService;

    /**
     * Constructor: initializes the controller with dependencies and view.
     *
     * @param metaController main controller handling navigation
     * @param attackService  service used to fetch available attacks
     * @param bugemonService service used for bugemon validation and persistence
     * @throws IOException if the view cannot be loaded
     */
    @Inject
    public AddBugemonScreenController(IMetaController metaController,
                                      AttackService attackService, BugemonService bugemonService) throws IOException {
        super(metaController, new AddBugemonScreenView());
        this.attackService = attackService;
        this.bugemonService = bugemonService;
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
     * Retrieves all available attacks from the JSON file.
     *
     * @return list of Attack objects
     */
    public List<Attack> getAllAttacks() {
        URL url = getClass().getResource(ATTACKS_JSON_PATH);
        return new ArrayList<>(attackService.getAllAttacks(url));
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
     * Creates a new Bugemon after validating all inputs.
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
    public void createBugemon(
            String name,
            Type type,
            int hp,
            int attack,
            int defence,
            int initiative,
            List<Attack> attacks,
            String spritePath,
            boolean isStarter
    ) {
        // Checking of inputs
        if (!isvalidateName(name)) return;
        if (!isvalidateType(type)) return;
        if (!isvalidateStats(hp, attack, defence, initiative)) return;
        if (!validateAttacks(attacks)) return;
        if (!isvalidateSprite(spritePath)) return;

        try {
            bugemonService.saveBugemon(name, type, hp, attack, defence, initiative, attacks, spritePath, isStarter);
            view.showSuccess("Bugemon crée !");
            view.resetFields();
        } catch (Exception e) {
            view.showError("Erreur lors de la sauvegarde : " + e.getMessage());
        }
    }

    /**
     * Validates the Bugemon name.
     *
     * @param name input name
     * @return true if valid, false otherwise
     */
    private boolean isvalidateName(String name) {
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
    private boolean isvalidateType(Type type) {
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
    private boolean isvalidateStats(int hp, int attack, int defence, int initiative) {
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
    private boolean validateAttacks(List<Attack> attacks) {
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
    private boolean isvalidateSprite(String spritePath) {
        if (spritePath == null || spritePath.isBlank() || spritePath.equals("Sprite")) {
            view.showError("Le sprite est vide");
            return false;
        }
        return true;
    }

    /**
     * Checks if a Bugemon with the given name already exists.
     *
     * @param name Bugemon name
     * @return true if it exists, false otherwise
     */
    public boolean bugemonExists(String name) {
        return bugemonService.existsByName(name);
    }


}


