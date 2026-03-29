package ulb.models.combat;

// Java imports
import java.util.Random;
import java.util.Deque;
import java.util.List;
import java.util.ArrayDeque;

// Project imports
import ulb.models.DamageCalculator;
import ulb.models.Inventory;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;
import ulb.models.GameObject;

/**
 * Executes a turn-based combat between two teams.
 * The engine returns combat events as {@link CombatStep} objects.
 */
public class CombatEngine {

    public enum CombatState {
        WAITING_FOR_INPUT, // Waiting for buttons
        PROCESSING, // Logic running
        WAITING_FOR_SWITCH, // Bugemon died
        FINISHED // Combat over
    }

    private final Random random;
    private Team playerTeam;
    private Team enemyTeam;
    private Inventory playerInventory;
    private Deque<CombatStep> pendingCombatSteps;
    private CombatResult combatResult;
    private CombatState currentState;
    private boolean combatStarted = false;

    public CombatEngine() {
        this(new Random());
    }

    public CombatEngine(Random random) {
        this.random = random;
        this.playerTeam = new Team("playerTeam");
        this.enemyTeam = new Team("enemyTeam");
        this.pendingCombatSteps = new ArrayDeque<>();
        this.combatResult = new CombatResult(null, null);

        this.playerInventory = new Inventory();
        this.currentState = CombatState.WAITING_FOR_INPUT;
    }

    /**
     * Constructor with teams as parameters
     */
    public CombatEngine(Team playerTeam, Team enemyTeam) {
        this(new Random());
        this.playerTeam = playerTeam;
        this.enemyTeam = enemyTeam;
    }

    /**
     * Executes the next step of the combat and returns it. If there are pending steps (e.g. from a previous attack), returns the next pending step. Otherwise, executes the next turn of the combat and returns the resulting step.
    */
    public CombatStep nextStep() {
        if (!combatStarted && enemyTeam.getActiveBugemon() != null) {
            combatStarted = true;
            addCombatStep(StepType.START, 
                    "Un " + enemyTeam.getActiveBugemon().getName() + " sauvage apparaît !", null, 
                    enemyTeam.getActiveBugemon(), null);
        }

        if (!pendingCombatSteps.isEmpty()) { // if something in queue handle that first
            return pendingCombatSteps.pollFirst();
        }

        if (currentState == CombatState.FINISHED) { //if combat is over
            return null;
        }

        return null; 
    }

    public void queuePlayerAttack(Attack attack) {

        if (currentState != CombatState.WAITING_FOR_INPUT)
            return;

        currentState = CombatState.PROCESSING;

        processTurn(attack);
        // reset state
        if (currentState == CombatState.PROCESSING) {
            currentState = CombatState.WAITING_FOR_INPUT;
        }
    }


    public void queuePlayerBugemonSwitch(Bugemon newActiveBugemon) {
        if (currentState != CombatState.WAITING_FOR_INPUT && currentState != CombatState.WAITING_FOR_SWITCH) return;

        boolean isForced = (currentState == CombatState.WAITING_FOR_SWITCH);
        currentState = CombatState.PROCESSING;

        Bugemon oldActiveBugemon = playerTeam.getActiveBugemon();
        playerTeam.setActiveBugemon(newActiveBugemon);
        oldActiveBugemon.markCombatParticipation();
        newActiveBugemon.markCombatParticipation();
        addCombatStep(StepType.SWITCH,  "En avant " + newActiveBugemon.getName() + " !", newActiveBugemon, oldActiveBugemon, null);

        if (!isForced) { // Enemy gets free hit on voluntary switch
            queueEnemyTurn();
        }

        // reset state
        if (currentState == CombatState.PROCESSING) {
            currentState = CombatState.WAITING_FOR_INPUT;
        }
    }

    public void queuePlayerFlee() {
        currentState = CombatState.FINISHED;
        combatResult.setWinningTeam(enemyTeam);
        combatResult.setLosingTeam(playerTeam);
        addCombatStep(StepType.END, "Vous avez pris la fuite !", null, null, null);
    }

    /**
     * Picks one random move from the attacker's move set.
     *
     * @throws IllegalStateException if attacker is null or has no moves
     */
    public Attack pickRandomAttack(Bugemon attacker) {
        if (attacker == null) {
            throw new IllegalStateException("Impossible de choisir une attaque : l'attaquant est null");
        }

        List<Attack> moveSet = attacker.getMoveSet();
        if (moveSet == null || moveSet.isEmpty()) {
            throw new IllegalStateException("Impossible de choisir une attaque : l'attaquant n'a pas de capacités.");
        }

        int randomIndex = random.nextInt(moveSet.size());
        return moveSet.get(randomIndex);
    }

    public void useItem(GameObject object, Bugemon target) {
        if (currentState != CombatState.WAITING_FOR_INPUT)
            return;

        currentState = CombatState.PROCESSING;
        Bugemon playerBugemon = playerTeam.getActiveBugemon();
        Bugemon enemyBugemon = enemyTeam.getActiveBugemon();
        playerInventory.useGameObject(object, playerBugemon, enemyBugemon);
        addCombatStep(StepType.ITEM, "Vous utilisez " + object.getName() + " sur " + target.getName()
                , null, target, null);
        queueEnemyTurn();
        if (currentState == CombatState.PROCESSING) {
            currentState = CombatState.WAITING_FOR_INPUT;
        }

    }

    // Getters
    public boolean isCombatFinished() {
        return currentState == CombatState.FINISHED;
    }

    public boolean isWaitingForSwitch() {
        return currentState == CombatState.WAITING_FOR_SWITCH;
    }

    public boolean isWaitingForInput() {
        return currentState == CombatState.WAITING_FOR_INPUT;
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

    public Inventory getPlayerInventory() { 
        return playerInventory; 
    }

    // Setters
    public void setPlayerTeam(Team playerTeam) {
        this.playerTeam = playerTeam;
    }

    public void setEnemyTeam(Team enemyTeam) {
        this.enemyTeam = enemyTeam;
    }

    public boolean hasPlayerWon() {
        return combatResult.hasPlayerWon(playerTeam);
    }

    public void initializeInventory(Inventory inventory) {
        this.playerInventory = inventory;
    }


    /**
     * Determines which Bugemon attacks first based on their initiative stat.
     * @return the Bugemon that hits first
     */
    public Bugemon getFirstToHit(Bugemon playerBug, Bugemon enemyBug) {
        return (playerBug.getInitiative() >= enemyBug.getInitiative()) ? playerBug : enemyBug;
    }

    private void processTurn(Attack playerAttack) {
        Bugemon playerBugemon = playerTeam.getActiveBugemon();
        playerBugemon.markCombatParticipation();
        Bugemon enemyBugemon = enemyTeam.getActiveBugemon();
        Attack enemyAttack = pickRandomAttack(enemyBugemon);
        Bugemon first = getFirstToHit(playerBugemon, enemyBugemon); // Determine who attacks first using initiative

        if (first == playerBugemon) {
            executeAttackLogic(playerBugemon, enemyBugemon, playerAttack, false);
            if (enemyBugemon.isAlive() && currentState != CombatState.FINISHED) {
                executeAttackLogic(enemyBugemon, playerBugemon, enemyAttack, true);
            }
        } else {
            addCombatStep(StepType.INFO, enemyBugemon.getName()
                    + " est plus rapide et attaque en premier !", enemyBugemon, playerBugemon, null);
            executeAttackLogic(enemyBugemon, playerBugemon, enemyAttack, true);

            if (playerBugemon.isAlive() && currentState != CombatState.FINISHED) {
                executeAttackLogic(playerBugemon, enemyBugemon, playerAttack, false);
            }
        }
    }

    private void executeAttackLogic(Bugemon attacker, Bugemon defender, Attack attack, boolean defenderIsPlayerTeam) {
        float multiplier = applyDamage(attacker, defender, attack);
        logEffectiveness(multiplier, attacker, defender, attack);

        if (!defender.isAlive()) {
            resolveKnockout(attacker, defender, attack, defenderIsPlayerTeam);
        }
    }

    private float applyDamage(Bugemon attacker, Bugemon defender, Attack attack) {
        DamageCalculator damageCalculator = new DamageCalculator(attacker, defender, attack);
        int damage = (int) damageCalculator.calculateDamage();

        defender.takeDamage(damage);

        String message = String.format("%s utilise %s ! %s perd %d PV.",
                attacker.getName(),
                attack.getName(),
                defender.getName(),
                damage);

        addCombatStep(StepType.ATTACK, message, attacker, defender, attack);

        return damageCalculator.getMultiplier();
    }

    private void logEffectiveness(float multiplier, Bugemon attacker, Bugemon defender, Attack attack) {
        if (multiplier == 1.5f) {
            addCombatStep(StepType.ATTACK, "C'est super efficace !", attacker, defender, attack);
        } else if (multiplier == 0.75f) {
            addCombatStep(StepType.ATTACK, "Ce n'est pas très efficace...", attacker, defender, attack);
        }
    }


    private void resolveKnockout(Bugemon attacker, Bugemon defender, Attack attack, boolean defenderIsPlayerTeam) {
        addCombatStep(StepType.KO, defender.getName() + " est K.O. !", attacker, defender, attack);

        Team losingTeam = defenderIsPlayerTeam ? playerTeam : enemyTeam;
        Team winningTeam = defenderIsPlayerTeam ? enemyTeam : playerTeam;
        handleKnockout(winningTeam, losingTeam);
    }

    /**
     * Handles the knockout of a Bugemon. If the losingTeam team has another alive
     * Bugemon, queues a SWITCH step. Otherwise, finishes the combat.
     * 
     * @param winningTeam the team that caused the knockout
     * @param losingTeam  the team that lost the Bugemon
     */
    private void handleKnockout(Team winningTeam, Team losingTeam) {
        if (losingTeam.hasAliveBugemon()) {
            if (losingTeam == enemyTeam) {
                Bugemon newBugemon = losingTeam.switchToRandomAlive();
                addCombatStep(StepType.SWITCH, losingTeam.getName() + " envoie " + newBugemon.getName(), newBugemon,
                        null, null);
            } else {
                currentState = CombatState.WAITING_FOR_SWITCH;
                addCombatStep(StepType.WAITING, "Votre Bugemon est K.O. ! Choisissez-en un autre !", null, null, null);
            }
        } else {
            finishCombat(winningTeam, losingTeam);
        }
    }

    /**
     * Marks combat as finished and queues END step.
     */
    private void finishCombat(Team winningTeam, Team losingTeam) {
        currentState = CombatState.FINISHED;
        combatResult.setWinningTeam(winningTeam);
        combatResult.setLosingTeam(losingTeam);
        String winMsg = winningTeam == playerTeam ? "Vous avez gagné !" : "Vous avez perdu !";
        addCombatStep(StepType.END, winMsg, null, null, null);
    }

    private void queueEnemyTurn() {
        if (currentState == CombatState.FINISHED)
            return;

        Bugemon enemyBugemon = enemyTeam.getActiveBugemon();
        Bugemon playerBugemon = playerTeam.getActiveBugemon();

        Attack attack = pickRandomAttack(enemyBugemon);
        executeAttackLogic(enemyBugemon, playerBugemon, attack, true);
    }

    private void addCombatStep(StepType type, String message, Bugemon attacker, Bugemon defender, Attack attack) {
        pendingCombatSteps.addLast(new CombatStep(type, message, attacker, defender, attack));
    }
}
