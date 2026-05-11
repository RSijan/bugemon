package ulb.models.combat;

import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;

/**
 * Manager responsible for the overall state of the combat and the teams.
 * Checks health points (KOs), manages transition states
 * (waiting for a replacement, combat finished), and determines the winning team.
 */
public class TeamCombatManager {
    public enum CombatState {
        WAITING_FOR_INPUT, PROCESSING, WAITING_FOR_SWITCH, FINISHED
    }

    private Team playerTeam;
    private Team enemyTeam;
    private CombatState currentState;
    private final CombatResult combatResult;
    private final CombatLogger logger;

    public TeamCombatManager(Team playerTeam, Team enemyTeam, CombatLogger logger) {
        this.playerTeam = playerTeam;
        this.enemyTeam = enemyTeam;
        this.logger = logger;
        this.currentState = CombatState.WAITING_FOR_INPUT;
        this.combatResult = new CombatResult(null, null);
    }

    /**
     * Checks the health of both active Bugemons and triggers knockout resolutions if any have fainted.
     */
    public void checkCasualties() {
        Bugemon playerBugemon = playerTeam.getActiveBugemon();
        Bugemon enemyBugemon = enemyTeam.getActiveBugemon();

        if (!enemyBugemon.isAlive()) {
            resolveKnockout(playerTeam, enemyTeam, enemyBugemon);
        } else if (!playerBugemon.isAlive()) {
            resolveKnockout(enemyTeam, playerTeam, playerBugemon);
        }
    }

    /**
     * Handles the aftermath of a Bugemon fainting, including logging, forced switching, or ending the combat.
     * @param winningTeam The team whose Bugemon survived.
     * @param losingTeam The team whose Bugemon fainted.
     * @param knockedOutBugemon The Bugemon that fainted.
     */
    private void resolveKnockout(Team winningTeam, Team losingTeam, Bugemon knockedOutBugemon) {
        Bugemon attacker = winningTeam.getActiveBugemon();
        logger.logKO(attacker, knockedOutBugemon);

        if (losingTeam.hasAliveBugemon()) {
            if (losingTeam == enemyTeam && losingTeam.getPlayerId() == null) {
                Bugemon newBugemon = losingTeam.switchToRandomAlive();
                logger.logSwitch(newBugemon, null);
            } else {
                setState(CombatState.WAITING_FOR_SWITCH);
                logger.logWaitingSwitch();
            }
        } else {
            finishCombat(winningTeam, losingTeam);
        }
    }

    /**
     * Concludes the combat, resets all temporary stats, and registers the final results.
     * @param winningTeam The overall winner of the combat.
     * @param losingTeam The overall loser of the combat.
     */
    public void finishCombat(Team winningTeam, Team losingTeam) {
        setState(CombatState.FINISHED);
        resetAllStats();
        combatResult.setWinningTeam(winningTeam);
        combatResult.setLosingTeam(losingTeam);
        logger.logEnd(winningTeam == playerTeam);
    }

    /**
     * Resets the temporary stat changes of all Bugemons in both teams back to their base values.
     */
    private void resetAllStats() {
        for (Bugemon b : playerTeam.getMembers()) b.resetStatToBase();
        for (Bugemon b : enemyTeam.getMembers()) b.resetStatToBase();
    }


    public void setState(CombatState state) { this.currentState = state; }
    public CombatState getState() { return currentState; }
    public CombatResult getCombatResult() { return combatResult; }
    public boolean isCombatFinished() { return currentState == CombatState.FINISHED; }

    public Team getPlayerTeam() { return playerTeam; }
    public void setPlayerTeam(Team playerTeam) { this.playerTeam = playerTeam; }
    public Team getEnemyTeam() { return enemyTeam; }
    public void setEnemyTeam(Team enemyTeam) { this.enemyTeam = enemyTeam; }
}