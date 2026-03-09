package ulb.models.combat;

import java.util.*;

import ulb.PlayerState;
import ulb.models.DamageCalculator;
import ulb.models.Inventory;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;

import java.util.List;
import ulb.models.GameObject;

/**
 * * Executes an automatic turn-based combat between two teams.
 * The engine returns combat events as {@link CombatStep} objects.
 */
public class CombatEngine {

    public enum CombatState {
        WAITING_FOR_INPUT, // Controlled: Waiting for buttons
        PROCESSING, // Logic running / Auto-Combat running
        WAITING_FOR_SWITCH, // Bugemon died in Controlled mode
        FINISHED // Combat over
    }

    private final PlayerState playerState;
    private final boolean isAutoCombat;
    private boolean autoPlayerTurn = true;
    private final Random random;
    private Team playerTeam;
    private Team enemyTeam;
    private Inventory playerInventory;
    private Deque<CombatStep> pendingCombatSteps;
    private CombatResult combatResult;
    private CombatState currentState;
    private boolean combatStarted = false;

    public CombatEngine(PlayerState playerState) {
        this(false, playerState);
    }

    public CombatEngine(boolean isAutoCombat, PlayerState playerState) {
        this(new Random(), isAutoCombat, playerState);
    }

    public CombatEngine(Random random, boolean isAutoCombat, PlayerState playerState) {
        this.random = random;
        this.isAutoCombat = isAutoCombat;
        this.playerTeam = new Team("playerTeam");
        this.enemyTeam = new Team("enemyTeam");
        this.pendingCombatSteps = new ArrayDeque<>();
        this.combatResult = new CombatResult(null, null);
        this.playerState = playerState;

        this.playerInventory = new Inventory();
        // If Auto, we start processing immediately. If Controlled, we wait.
        this.currentState = isAutoCombat ? CombatState.PROCESSING : CombatState.WAITING_FOR_INPUT;
    }

    /**
     * Constructor with teams as parameters
     */
    public CombatEngine(Team playerTeam, Team enemyTeam, boolean isAutoCombat, PlayerState playerState) {
        this(new Random(), isAutoCombat, playerState);
        this.playerTeam = playerTeam;
        this.enemyTeam = enemyTeam;
    }

    /**
     * Executes the next step of the combat and returns it. If there are pending steps (e.g. from a previous attack), returns the next pending step. Otherwise, executes the next turn of the combat and returns the resulting step.
    */
    public CombatStep nextStep() {
        if (!combatStarted && enemyTeam.getActiveBugemon() != null) {
            combatStarted = true;
            pendingCombatSteps.addLast(new CombatStep(StepType.START, "Un " + enemyTeam.getActiveBugemon().getName() + " sauvage apparaît !", null, enemyTeam.getActiveBugemon(), null));
            
            if (isAutoCombat) {
                Bugemon player = playerTeam.getActiveBugemon();
                Bugemon ennemy = enemyTeam.getActiveBugemon();
                if (player != null && ennemy != null && ennemy.getInitiative() > player.getInitiative()) {
                    autoPlayerTurn = false;
                    pendingCombatSteps.addLast(new CombatStep(StepType.INFO, ennemy.getName() + " est plus rapide et commence le combat !", ennemy, player, null));
                }
            }
        }

        if (!pendingCombatSteps.isEmpty()) { // if something in queue handle that first
            return pendingCombatSteps.pollFirst();
        }

        if (currentState == CombatState.FINISHED) { //if combat is over
            return null;
        }

        if (isAutoCombat) { // if auto, we process turns until we have something to show or combat is finished
            if (checkWinCondition()) {
                return pendingCombatSteps.pollFirst();
            }
            performSingleAutoAction();
            return pendingCombatSteps.pollFirst();
        }

        return null; 
    }

    private void performSingleAutoAction() {
        if (currentState == CombatState.FINISHED)
            return;

        if (autoPlayerTurn) {
            Bugemon playerBugemon = playerTeam.getActiveBugemon();
            Bugemon enemyBugemon = enemyTeam.getActiveBugemon();

            Attack playerAttack = pickRandomAttack(playerBugemon);
            executeAttackLogic(playerBugemon, enemyBugemon, playerAttack, false);
        } else {
            queueEnemyTurn(); // enemy acts on its own click/step
        }

        if (currentState != CombatState.FINISHED) {
            autoPlayerTurn = !autoPlayerTurn;
        }
    }

    private void processTurn(Attack playerAttack) {

        Bugemon playerBugemon = playerTeam.getActiveBugemon();
        Bugemon enemyBugemon = enemyTeam.getActiveBugemon();

        Attack enemyAttack = pickRandomAttack(enemyBugemon);

        // Determine who attacks first using initiative
        DamageCalculator calculator = new DamageCalculator(playerBugemon, enemyBugemon, playerAttack);
        Bugemon first = calculator.getFirstToHit();

        if (first == playerBugemon) {

            executeAttackLogic(playerBugemon, enemyBugemon, playerAttack, false);

            if (enemyBugemon.isAlive() && currentState != CombatState.FINISHED) {
                executeAttackLogic(enemyBugemon, playerBugemon, enemyAttack, true);
            }

        } else {
            pendingCombatSteps.addLast(new CombatStep(StepType.INFO, enemyBugemon.getName() + " est plus rapide et attaque en premier !", enemyBugemon, playerBugemon, null));
            executeAttackLogic(enemyBugemon, playerBugemon, enemyAttack, true);

            if (playerBugemon.isAlive() && currentState != CombatState.FINISHED) {
                executeAttackLogic(playerBugemon, enemyBugemon, playerAttack, false);
            }
        }
    }


    public void queuePlayerAttack(Attack attack) {

        if (isAutoCombat || currentState != CombatState.WAITING_FOR_INPUT)
            return;

        currentState = CombatState.PROCESSING;
        Bugemon playerBugemon = playerTeam.getActiveBugemon();
        Bugemon enemyBugemon = enemyTeam.getActiveBugemon();

        processTurn(attack);
        // reset state
        if (currentState == CombatState.PROCESSING) {
            currentState = CombatState.WAITING_FOR_INPUT;
        }
    }


    public void queuePlayerBugemonSwitch(Bugemon newActiveBugemon) {
        if (isAutoCombat) return;
        if (currentState != CombatState.WAITING_FOR_INPUT && currentState != CombatState.WAITING_FOR_SWITCH) return;

        boolean isForced = (currentState == CombatState.WAITING_FOR_SWITCH);
        currentState = CombatState.PROCESSING;

        Bugemon oldActiveBugemon = playerTeam.getActiveBugemon();
        playerTeam.setActiveBugemon(newActiveBugemon);

        pendingCombatSteps.addLast(new CombatStep(StepType.SWITCH, "En avant " + newActiveBugemon.getName() + " !", newActiveBugemon, oldActiveBugemon, null));

        if (!isForced) { // Enemy gets free hit on voluntary switch
            queueEnemyTurn();
        }

        // reset state
        if (currentState == CombatState.PROCESSING) {
            currentState = CombatState.WAITING_FOR_INPUT;
        }
    }

    public void queuePlayerFlee() {
        finishCombat(playerTeam, enemyTeam);
        pendingCombatSteps.addLast(new CombatStep(StepType.END, "Vous avez pris la fuite !", null, null, null));
    }


    private void queueEnemyTurn() {
        if (currentState == CombatState.FINISHED) return;

        Bugemon enemyBugemon = enemyTeam.getActiveBugemon();
        Bugemon playerBugemon = playerTeam.getActiveBugemon();

        Attack attack = pickRandomAttack(enemyBugemon);
        executeAttackLogic(enemyBugemon, playerBugemon, attack, true);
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
            if (losingTeam == enemyTeam || isAutoCombat) {
                Bugemon newBugemon = losingTeam.switchToRandomAlive();
                pendingCombatSteps.addLast(new CombatStep(StepType.SWITCH,
                        losingTeam.getName() + " envoie " + newBugemon.getName(), newBugemon, null, null));
            } else {
                currentState = CombatState.WAITING_FOR_SWITCH;
                pendingCombatSteps.addLast(
                        new CombatStep(StepType.WAITING, "Votre Bugemon est K.O. ! Choisissez-en un autre !", null, null, null));
            }
        } else {
            finishCombat(winningTeam, losingTeam);
        }
    }

    private boolean checkWinCondition() {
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

    /**
     * Marks combat as finished and queues END step.
     */
    public void finishCombat(Team winningTeam, Team losingTeam) {
        currentState = CombatState.FINISHED;
        combatResult.setWinningTeam(winningTeam);
        combatResult.setLosingTeam(losingTeam);
        String winMsg = winningTeam == playerTeam ? "Vous avez gagné !" : "Vous avez perdu !";
        pendingCombatSteps
                .addLast(new CombatStep(StepType.END, winMsg, null, null, null));
    }

    public void executeAttackLogic(Bugemon attacker, Bugemon defender, Attack attack, boolean defenderIsPlayerTeam){
        DamageCalculator damageCalculator = new DamageCalculator(attacker, defender, attack);
        float multiplier = damageCalculator.getMultiplier();
        int damage = (int)damageCalculator.calculateDamage();
        defender.takeDamage(damage);

        pendingCombatSteps.addLast(new CombatStep(
                StepType.ATTACK,
                attacker.getName() + " utilise " + attack.getName() + " ! "
                        + defender.getName() + " perd " + damage + " PV.",
                attacker, defender, attack));

        if (multiplier == 1.5f) {
            pendingCombatSteps.addLast(new CombatStep(
                    StepType.ATTACK,
                    "C'est super efficace !",
                    attacker, defender, attack));
        } else if (multiplier == 0.75f) {
            pendingCombatSteps.addLast(new CombatStep(
                    StepType.ATTACK,
                    "Ce n'est pas très efficace...",
                    attacker, defender, attack));
        }

        // Check for K.O.
        if (!defender.isAlive()) {
            pendingCombatSteps.addLast(new CombatStep(
                    StepType.KO,
                    defender.getName() + " est K.O. !",
                    attacker, defender, attack));

            // Identify who won/lost this specific interaction
            Team losingTeam = defenderIsPlayerTeam ? playerTeam : enemyTeam;
            Team winningTeam = defenderIsPlayerTeam ? enemyTeam : playerTeam;
            handleKnockout(winningTeam, losingTeam);
        }
    }

    public void useItem(GameObject object, Bugemon target) {
        if (isAutoCombat || currentState != CombatState.WAITING_FOR_INPUT)
            return;

        currentState = CombatState.PROCESSING;
        Bugemon playerBugemon = playerTeam.getActiveBugemon();
        Bugemon enemyBugemon = enemyTeam.getActiveBugemon();
        playerInventory.useGameObject(object, playerBugemon, enemyBugemon);
        pendingCombatSteps.addLast(new CombatStep(StepType.ITEM, "Vous utilisez " + object.getName() + " sur " + target.getName()
                , null, target, null));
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

    public Inventory getPlayerInventory() { return playerInventory; }

    // Setters
    public void setPlayerTeam(Team playerTeam) {
        this.playerTeam = playerTeam;
    }

    public void setEnemyTeam(Team enemyTeam) {
        this.enemyTeam = enemyTeam;
    }

    public boolean playerHasWon() {
        return combatResult.playerWon(playerTeam);
    }

    public void initializeInventory(Inventory inventory) {
        this.playerInventory = inventory;
    }


}
