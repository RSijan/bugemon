package ulb.controllers.combat;

import ulb.controllers.Controller;
import ulb.controllers.MetaController;
import ulb.PlayerState;
import ulb.models.Inventory;
import ulb.models.GameObject;
import ulb.models.team.Team;
import ulb.views.combat.ControlledCombatFXMLController;


import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.combat.CombatEngine;
import ulb.models.combat.CombatStep;

import java.io.IOException;
import java.util.List;

public class ControlledCombatController extends Controller<ControlledCombatFXMLController>{

    private CombatEngine controlledCombatEngine;
    private PlayerState playerState;

    public ControlledCombatController(MetaController metaController, PlayerState playerState) throws IOException {
        super(metaController, new ControlledCombatFXMLController());
        this.view.setController(this);
        this.playerState = playerState;
        this.controlledCombatEngine = new CombatEngine();
    }

    public void startCombat(Team playerTeam, Team enemyTeam) throws Exception{
        for(Bugemon b : playerTeam.getMembers()) b.resetCombatParticipation();
        if(playerTeam.getActiveBugemon() != null) {
            Bugemon b = playerTeam.getActiveBugemon();
            b.markCombatParticipation();
        }
        System.out.println(playerTeam.getActiveBugemon().getLevel().getLevel() + "Le niveau et l'xp: " + playerTeam.getActiveBugemon().getLevel().getXp());
        controlledCombatEngine.setPlayerTeam(playerTeam);
        controlledCombatEngine.setEnemyTeam(enemyTeam);
        controlledCombatEngine.initializeInventory(playerState.getInventory());

        this.view.initializeUI();
    }

    public void executeAttack(Attack attack){
        controlledCombatEngine.queuePlayerAttack(attack);
    }

    public void executeSwitch(Bugemon target) {
        controlledCombatEngine.queuePlayerBugemonSwitch(target);
    }

    public void executeFlee() {
        controlledCombatEngine.queuePlayerFlee();
    }

    public void useItem(GameObject object, Bugemon target) {
        controlledCombatEngine.useItem(object, target);
    }
    public CombatStep getNextStep() {
        return controlledCombatEngine.nextStep();
    }

    public Bugemon getActivePlayerBugemon(){
        Team playerTeam = controlledCombatEngine.getPlayerTeam();
        return playerTeam.getActiveBugemon();
    }

    public Bugemon getActiveEnemyBugemon(){
        Team enemyTeam = controlledCombatEngine.getEnemyTeam();
        return enemyTeam.getActiveBugemon();
    }

    public List<Bugemon> getPlayerTeamBugemon(){
        Team playerTeam = controlledCombatEngine.getPlayerTeam();
        return playerTeam.getMembers();
    }

    public Inventory getPlayerInventory() {
        return controlledCombatEngine.getPlayerInventory();
    }

    public boolean isCombatFinished() {
        return controlledCombatEngine.isCombatFinished();
    }

    public boolean isForcedSwitch() {
        return controlledCombatEngine.isWaitingForSwitch();
    }

    public void resetCombatEngine() {
        this.controlledCombatEngine = new CombatEngine();
    }

    public boolean playerWon() {
        return controlledCombatEngine.playerHasWon();
    }

    public void endCombat() throws Exception {
        if (controlledCombatEngine.playerHasWon()){
            metaController.playerWonGame();
        }
        else {
            metaController.playerLoseGame();
        }
    }

}
