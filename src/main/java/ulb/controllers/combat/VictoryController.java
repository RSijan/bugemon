package ulb.controllers.combat;

import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.MetaController;
import ulb.controllers.tower.FloorController;
import ulb.models.bugemonlevel.BugemonLevel;
import ulb.models.tower.BossRoom;
import ulb.views.combat.VictoryView;
import ulb.models.bugemon.Bugemon;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class VictoryController extends Controller<VictoryView> {

    private final FloorController floorController;
    private final PlayerState playerState;

    public VictoryController(MetaController metaController, FloorController floorController, PlayerState playerState) throws IOException {
        super(metaController, new VictoryView());
        this.floorController = floorController;
        this.playerState = playerState;
        this.view.setVictoryController(this);

    }



    public void initVictoryScreen() {
        BugemonLevel level = new BugemonLevel();
        int floorNumber = this.floorController.getFloorNumber();
        List<Bugemon> playerTeam = playerState.getPlayerTeam().getMembers();

        // On calcule l'XP (ici basée sur l'étage et la taille de l'équipe adverse)
        // Note : assure-toi que enemyTeamSize correspond bien à ce que tu veux
        int enemyTeamSize = playerTeam.size();
        boolean isBossFight = this.floorController.getRoom() instanceof BossRoom;

        int xpWon = level.calculateXpForLevel(floorNumber, enemyTeamSize, isBossFight);

        // On prépare les lignes de texte pour la vue
        List<String> bugemonLines = new ArrayList<>();

        for (Bugemon b : playerTeam) {
            // 1. On donne l'XP au Bugemon (si ta classe Bugemon le permet)
            // b.addExperience(xpWon);

            // 2. On prépare le texte à afficher
            String line = b.getName() + " : +" + xpWon + " XP";
            bugemonLines.add(line);
        }

        // 3. On envoie tout à la vue pour l'affichage
        this.view.displayStats(xpWon, bugemonLines);
    }

    public void continueGame() throws Exception {
        this.metaController.onCombatFinished();
    }
}