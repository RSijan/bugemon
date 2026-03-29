package ulb.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.parsers.AttackParser;
import ulb.views.AddBugemonScreenView;
import ulb.views.TitleScreenView;
import ulb.models.team.BugemonSelector;



import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;


import static ulb.config.Config.ATTACKS_JSON_PATH;
import static ulb.models.parsers.BugemonParser.saveBugemon;

@Singleton
public class AddBugemonScreenController extends Controller<AddBugemonScreenView> {

    private final BugemonSelector bugemonSelector;
    @Inject
    public AddBugemonScreenController(IMetaController metaController,BugemonSelector bugemonSelector) throws IOException {
        super(metaController, new AddBugemonScreenView());
        this.view.setController(this);
        this.bugemonSelector = bugemonSelector;

    }
    public void showTitleScreen(){
        view.resetFields();
        this.metaController.returnTitleScreen();
    }

    public List<Attack> getAllAttacks() {
        URL url = getClass().getResource(ATTACKS_JSON_PATH);
        return new ArrayList<>(AttackParser.parseAttacks(url));
    }

    @Override
    public void afterShow() {
        view.setAttacks(this.getAllAttacks());
    }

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
        if (!validateName(name)) return;
        if (!validateType(type)) return;
        if (!validateStats(hp, attack, defence, initiative)) return;
        if (!validateAttacks(attacks)) return;
        if (!validateSprite(spritePath)) return;

        try {
            saveBugemon(name, type, hp, attack, defence, initiative, attacks, spritePath, isStarter);
            view.showSuccess("Bugemon crée !");
            view.resetFields();
        } catch (Exception e) {
            view.showError("Erreur lors de la sauvegarde : " + e.getMessage());
        }
    }

    private boolean validateName(String name) {
        if (name == null || name.isBlank()) {
            view.showError("Le nom est vide");
            return false;
        }
        if (bugemonExists(name)) {
            view.showError("Ce Bugemon existe déjà");
            return false;
        }
        return true;
    }

    private boolean validateType(Type type) {
        if (type == null) {
            view.showError("Le type est vide");
            return false;
        }
        return true;
    }

    private boolean validateStats(int hp, int attack, int defence, int initiative) {
        if (hp <= 0 || attack <= 0 || defence <= 0 || initiative <= 0) {
            view.showError("Les stats doivent être des entiers supérieurs à 0");
            return false;
        }
        return true;
    }

    private boolean validateAttacks(List<Attack> attacks) {
        if (attacks == null || attacks.isEmpty()) {
            view.showError("Choisis au moins une attaque");
            return false;
        }
        return true;
    }

    private boolean validateSprite(String spritePath) {
        if (spritePath == null || spritePath.isBlank() || spritePath.equals("Sprite")) {
            view.showError("Le sprite est vide");
            return false;
        }
        return true;
    }

    public boolean bugemonExists(String name) {
        String cleanName = name.trim();

        return bugemonSelector.getAvailableBugemons()
                .stream()
                .anyMatch(b -> b.getName().trim().equalsIgnoreCase(cleanName));
    }
}


