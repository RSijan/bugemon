package ulb.models;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import java.util.List;

/**
 * * Executes an automatic turn-based combat between two teams.
 * The engine returns combat events as {@link CombatStep} objects.
 */
public class AutoCombat {

    private final Random random;
    private Team playerTeam;
    private Team enemyTeam;
    private Deque<CombatStep> pendingCombatSteps;
    private boolean isPlayersTurn;
    private boolean isCombatFinished;
    private CombatResult combatResult;

    public AutoCombat() {
        this(new Random());
    }

    /**
     * Construtor with random as parameter for better tests
     * @param random
     */
    public AutoCombat(Random random){
        this.random = random;
        this.playerTeam = new Team("playerTeam");
        this.enemyTeam = new Team("enemyTeam");
        this.pendingCombatSteps = new ArrayDeque<>();
        this.isPlayersTurn = true;
        this.isCombatFinished = false;
        this.combatResult = new CombatResult(null, null);
    }

    /**
     * Executes the next step of the combat and returns it. If there are pending steps (e.g. from a previous attack), returns the next pending step. Otherwise, executes the next turn of the combat and returns the resulting step.
    */
    public CombatStep nextStep() {
        CombatStep queuedStep = pollPendingStep();
        if (queuedStep != null) {
            return queuedStep;
        }

        if (isCombatFinished) {
            return endStep("Combat is over");
        } 

        if (tryFinishDueToNoAvailableBugemon()) {
            return pendingCombatSteps.pollFirst();
        }

        resolveCurrentTurn();
        isPlayersTurn = !isPlayersTurn;
        return pendingCombatSteps.pollFirst();

    }

    /**
     * Polls the next pending combat step, or returns null if there are no pending steps.
     */
    private CombatStep pollPendingStep() {
        return pendingCombatSteps.isEmpty() ? null : pendingCombatSteps.pollFirst();
    }

    /**
     * Creates an END step with the given message.
     * @param message the message to be included in the END step
     * @return a CombatStep of type END with the given message
     */
    private CombatStep endStep(String message) {
        return new CombatStep(StepType.END, message, null, null, null);
    }

    /**
     * Checks if the combat should end due to one or both teams having no available Bugemon. If so, marks combat as finished and queues the appropriate END step.
     * @return true if combat is finished, false otherwise
     */
    private boolean tryFinishDueToNoAvailableBugemon() {
        if (!playerTeam.hasAliveBugemon() && !enemyTeam.hasAliveBugemon()) {
            isCombatFinished = true;
            pendingCombatSteps.addLast(endStep("No bugemon available to fight"));
            return true;
        }
        if (!playerTeam.hasAliveBugemon()) {
            finishCombat(enemyTeam, playerTeam);
            return true;
        }
        if (!enemyTeam.hasAliveBugemon()) {
            finishCombat(playerTeam, enemyTeam);
            return true;
        }
        return false;
    }

    /**
     * Handles the current turn of the combat
     */
    private void resolveCurrentTurn() {
        Team attackerTeam = isPlayersTurn ? playerTeam : enemyTeam;
        Team defenderTeam = isPlayersTurn ? enemyTeam : playerTeam;

        Bugemon attacker = getActiveBugemon(attackerTeam, "attacker");
        Bugemon defender = getActiveBugemon(defenderTeam, "defender");

        Attack attack = pickRandomAttack(attacker);

        // When story 6 is implemented
        // int damage = calculateDamage(attacker, defender, attack)
        // attacker and defender are Bugemons

        // Current way to calculate damage
        int damage = attack.getPower();
        defender.takeDamage(damage);

        pendingCombatSteps.addLast(new CombatStep(
                StepType.ATTACK,
                attacker.getName() + " uses " + attack.getName() + "! "
                        + defender.getName() + " loses " + damage + " HP.",
                attacker, defender, attack));

        if (!defender.isAlive()) {
            pendingCombatSteps.addLast(
                    new CombatStep(StepType.KO, defender.getName() + " is K.O!", attacker, defender, attack));
            handleKnockout(attackerTeam, defenderTeam);
        }
    }

    /**
     * Returns the active Bugemon of the given team.
     * @param team the team whose active Bugemon is to be returned
     * @param role a string indicating the role of the team ("attacker" or "defender") for error messages
     * @throws IllegalStateException if the team has no active Bugemon
     */
    private Bugemon getActiveBugemon(Team team, String role) {
        Bugemon bugemon = team.getActiveBugemon();
        if (bugemon == null) {
            throw new IllegalStateException("Combat not initialized: " + role + " is null.");
        }
        return bugemon;
    }

    /**
     * Handles the knockout of a Bugemon. If the defender team has another alive Bugemon, queues a SWITCH step. Otherwise, finishes the combat.
     * @param attackerTeam the team that caused the knockout
     * @param defenderTeam the team that lost the Bugemon
     */
    private void handleKnockout(Team attackerTeam, Team defenderTeam) {
        if (defenderTeam.hasAliveBugemon()) {
            Bugemon switchedBugemon = defenderTeam.switchToRandomAlive();
            pendingCombatSteps.addLast(new CombatStep(
                    StepType.SWITCH,
                    defenderTeam.getName() + " sends " + switchedBugemon.getName() + "!",
                    switchedBugemon, null, null));
        } else {
            finishCombat(attackerTeam, defenderTeam);
        }
    }

    /**
     * Picks one random move from the attacker's move set.
     *
     * @throws IllegalStateException if attacker is null or has no moves
     */
    public Attack pickRandomAttack(Bugemon attacker) {

        if (attacker == null) {
            throw new IllegalStateException("Cannot pick attack : attacker is null");
        }

        List<Attack> moveSet = attacker.getMoveSet();
        if (moveSet == null || moveSet.isEmpty()) {
            throw new IllegalStateException("Cannot pick attack: attacker has no moves.");
        }
        int randomIndex = random.nextInt(moveSet.size());
        return moveSet.get(randomIndex);
    }

    /**
     * Marks combat as finished and queues END step.
     */
    public void finishCombat(Team winningTeam, Team losingTeam) {
        this.isCombatFinished = true;
        this.combatResult.setWinningTeam(winningTeam);
        this.combatResult.setLosingTeam(losingTeam);
        this.pendingCombatSteps
                .addLast(new CombatStep(StepType.END, winningTeam.getName() + " wins !", null, null, null));
    }


    // Getters
    public boolean isCombatFinished() {
        return isCombatFinished;
    }

    public CombatResult getCombatResult() {
        return combatResult;
    }

    public Team getPlayerTeam() {
        return playerTeam;
    }

    public Team getEnemyTeam() {
        return enemyTeam;
    }

    public boolean isPlayersTurn() {
        return isPlayersTurn;
    }


    // Setters
    public void setPlayerTeam(Team playerTeam) {
        this.playerTeam = playerTeam;
    }

    public void setEnemyTeam(Team enemyTeam) {
        this.enemyTeam = enemyTeam;
    }


}
