package ulb.controllers.combat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemonlevel.BugemonLevel;
import ulb.models.team.Team;
import ulb.models.tower.BossRoom;
import ulb.services.skilltree.PassiveSkillService;
import ulb.utils.Log;
import ulb.views.combat.VictoryView;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller responsible for managing the victory screen following a successful combat.
 * <p>
 * This class handles the post-battle logic, including calculating experience points (XP)
 * for participating Bugemons, updating their stats, and checking for level-ups.
 * It coordinates with the {@link IMetaController} to determine if the player should
 * proceed to a reward screen or return to the main game flow.
 * </p>
 */
@Singleton
public class VictoryController extends Controller<VictoryView> implements VictoryView.Listener {

    private final PlayerState playerState;
    private final PassiveSkillService passiveSkillService;

    private static final Log LOG = new Log(VictoryController.class);
    /**
     * Constructs a victory controller by injecting the necessary dependencies.
     * Initializes the view and sets up the listener for handling victory screen interactions.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @param playerState the player's state, including team and inventory
     * @throws IOException if an error occurs during view initialization
     */
    @Inject
    public VictoryController(IMetaController metaController, PlayerState playerState, PassiveSkillService passiveSkillService) throws IOException {
        super(metaController, new VictoryView());
        this.playerState = playerState;
        this.passiveSkillService = passiveSkillService;
        this.view.setListener(this);
    }

    /**
     * Initializes the victory screen by calculating XP rewards and updating Bugémon stats.
     * Displays the earned XP and participation details for each Bugémon that fought.
     */
    public void initVictoryScreen() {
        if (metaController.isNetworkCombat()) {
            this.view.displayStats(0, List.of("Vous avez vaincu votre adversaire en ligne !"));
            return;
        }

        BugemonLevel level = new BugemonLevel();
        int floorNumber = this.metaController.getFloorNumber();
        List<Bugemon> playerTeamMembers = playerState.getPlayerTeamMembers();
        Team activeTeam = playerState.getPlayerTeam();
        int enemyTeamSize = playerTeamMembers.size();
        boolean isBossFight = this.metaController.getRoom() instanceof BossRoom;
        int xpWon = level.calculateXpForLevel(floorNumber, enemyTeamSize, isBossFight);
        int totalParticipated = activeTeam.getParticipatedNumber();
        List<String> bugemonLines = new ArrayList<>();

        if (totalParticipated <= 0) {
            LOG.log("Victory screen initialized with 0 participants. Skipping XP rewards.");
            this.view.displayStats(0, List.of("Victoire ! (Aucun participant actif)"));
            return;
        }
        
        for (Bugemon b : playerTeamMembers) {
            if (b.hasParticipated()) {
                String line = b.getName() + " : +" + xpWon / totalParticipated + " XP";
                double xpMultiplier = passiveSkillService.getXpMultiplier();
                LOG.log("An xp multiplier of " + xpMultiplier + " has been applied due to skill tree bonuses");
                b.earnXp(floorNumber, enemyTeamSize, isBossFight, totalParticipated, xpMultiplier);
                bugemonLines.add(line);
            }
        }
        this.view.displayStats(xpWon, bugemonLines);
    }

    /**
     * Continues the game after a victory by checking for level-ups and transitioning accordingly.
     * If any Bugémon leveled up, handles level-up rewards; otherwise, proceeds with the game flow.
     */
    public void continueGame() {
        if (metaController.isNetworkCombat()) {
            this.metaController.onCombatFinished(true);
            return;
        }

        boolean hasABugemonLeveledUp = false;
        for (Bugemon bugemon : playerState.getPlayerTeamMembers()) {
            if (bugemon.hasLeveledUp()) {
                hasABugemonLeveledUp = true;
                this.metaController.handleBugemonLevelUpRewards();
                break;
            }
        }
        if (!hasABugemonLeveledUp) {
            this.metaController.onCombatFinished(true);
        }
    }
}
