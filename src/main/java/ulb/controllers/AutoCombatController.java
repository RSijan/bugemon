package ulb.controllers;

import ulb.models.*;
import ulb.models.team.BugemonSelector;
import ulb.utils.SpriteUtils;

import java.util.List;

public class AutoCombatController {
    
    private final AutoCombat autoCombatEngine;

    public AutoCombatController() {
        this(new AutoCombat());
    }

    public AutoCombatController(AutoCombat autoCombatEngine) {
        this.autoCombatEngine = autoCombatEngine;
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

    public void setupCombat() throws Exception{
        List<Bugemon> randomBugemons = BugemonSelector.extractAllBugemons();
        Bugemon playerBugemon = randomBugemons.get(0);
        Bugemon enemyBugemon = randomBugemons.get(1);
        Bugemon enemyBugemon2 = randomBugemons.get(2);

        Team playerTeam = new Team("playerTeam");
        Team enemyTeam = new Team("enemyTeam");

        playerBugemon.learnAttack(new Attack("tackle", 10, Type.LITHO, null));
        enemyBugemon.learnAttack(new Attack("tackle", 10, Type.LITHO, null));
        enemyBugemon2.learnAttack(new Attack("tackle", 10, Type.LITHO, null));

        
        playerTeam.addBugemon(playerBugemon);
        enemyTeam.addBugemon(enemyBugemon);
        enemyTeam.addBugemon(enemyBugemon2);

        autoCombatEngine.setPlayerTeam(playerTeam);
        autoCombatEngine.setEnemyTeam(enemyTeam);

    }
}
