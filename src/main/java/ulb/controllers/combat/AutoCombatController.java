package ulb.controllers.combat;

import ulb.config.Config;

import ulb.controllers.MetaController;
import ulb.PlayerState;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.Type;
import ulb.models.combat.CombatEngine;
import ulb.models.combat.CombatStep;
import ulb.models.team.Team;
import ulb.utils.SpriteUtils;
import ulb.views.combat.AutoCombatFXMLController;
import ulb.views.tower.FloorTextScreenView;
import ulb.controllers.Controller;

import java.util.List;

public class AutoCombatController extends Controller<AutoCombatFXMLController> {
    
    private CombatEngine autoCombatEngine;
    private final PlayerState playerState;

    public AutoCombatController(MetaController metaController, PlayerState gameState) throws Exception {
        super(metaController, new AutoCombatFXMLController());
        this.playerState = gameState;
        this.view.setController(this);
        this.autoCombatEngine = new CombatEngine(Config.COMBAT_IS_AUTO, playerState);
    }

    public CombatStep onNextStepRequested() {
        try {
            return autoCombatEngine.nextStep();
        } catch (IllegalStateException ex) {
            System.err.println(ex.getMessage());
            return null;
        }
    }

    public Bugemon getActivePlayerBugemon(){
        Team playerTeam = autoCombatEngine.getPlayerTeam();
        return playerTeam.getActiveBugemon();
    }

    public Bugemon getActiveEnemyBugemon(){
        Team enemyTeam = autoCombatEngine.getEnemyTeam();
        return enemyTeam.getActiveBugemon();
    }

    public boolean isCombatFinished(){
        return autoCombatEngine.isCombatFinished();
    }

    public void endCombat() throws Exception {
        if (autoCombatEngine.playerHasWon()){
            metaController.playerWonGame();
        }
        else {
            metaController.playerLoseGame();
        }
    }


    public void startCombat(Team playerTeam, Team enemyTeam) throws Exception{
        autoCombatEngine.setPlayerTeam(playerTeam);
        autoCombatEngine.setEnemyTeam(enemyTeam);
        autoCombatEngine.initializeInventory(playerState.getInventory());
        this.view.initializeUI();
    }

    public void resetCombatEngine() {
        this.autoCombatEngine = new CombatEngine(Config.COMBAT_IS_AUTO, playerState);
    }

    public boolean playerWon() {
        return autoCombatEngine.playerHasWon();
    }
}
