package ulb.models.combat;

// Java imports

import ulb.models.attack.Attack;
import ulb.models.damage.DamageCalculator;
import ulb.models.effect.Effect;
import ulb.models.effect.Stat;
import ulb.models.bugemon.Bugemon;
import ulb.models.gameobject.GameObject;
import ulb.models.gameobject.Inventory;
import ulb.models.team.Team;
import ulb.services.PassiveSkillService;
import ulb.utils.Log;

import java.util.*;

// Project imports

/**
 * Executes a turn-based combat between two teams.
 * The engine returns combat events as {@link CombatStep} objects.
 */
public class CombatEngine {
    private final Random random;
    private Team playerTeam;
    private Team enemyTeam;
    private Inventory playerInventory;
    private Deque<CombatStep> pendingCombatSteps;
    private CombatLogger logger;
    private CombatResult combatResult;
    private CombatState currentState;
    private EffectProcessor effectProcessor;
    private boolean combatStarted = false;
    private final List<ActiveEffect> activeEffects = new ArrayList<>();

    private PassiveSkillService passiveSkillService;

    private static final Log LOG = new Log(CombatEngine.class);

    /**
     * Creates a combat engine with default random generator and empty teams.
     */
    public CombatEngine() {
        this(new Random());
    }

    /**
     * Creates a combat engine with the provided random generator.
     *
     * @param random random source used for enemy attack and switch choices
     */
    public CombatEngine(final Random random) {
        this.random = random;
        this.playerTeam = new Team("playerTeam");
        this.enemyTeam = new Team("enemyTeam");
        this.pendingCombatSteps = new ArrayDeque<>();
        this.logger = new CombatLogger(pendingCombatSteps);
        this.combatResult = new CombatResult(null, null);
        this.playerInventory = new Inventory();
        this.currentState = CombatState.WAITING_FOR_INPUT;
        this.effectProcessor = new EffectProcessor(activeEffects, pendingCombatSteps);
    }


    public void initialize(PassiveSkillService skillService) {
        this.passiveSkillService = skillService;

        if (playerTeam == null) return;

        for (Bugemon b : playerTeam.getMembers()) {
            b.resetStatToBase();

            b.updateStat(Stat.ATTACK, skillService.getStatBonus(Stat.ATTACK));
            b.updateStat(Stat.DEFENSE, skillService.getStatBonus(Stat.DEFENSE));
            b.updateStat(Stat.INITIATIVE, skillService.getStatBonus(Stat.INITIATIVE));
        }
    }

    /**
     * Returns the next queued combat step, creating the initial start step if needed.
     *
     * @return next combat step, or {@code null} if no step is available
     */
    public CombatStep nextStep() {
        if (!combatStarted && enemyTeam.getActiveBugemon() != null) {
            combatStarted = true;
            logger.logStart(enemyTeam);
        }
        if (!pendingCombatSteps.isEmpty()) {
            // if something in queue handle that first
            return pendingCombatSteps.pollFirst();
        }
        if (currentState == CombatState.FINISHED) {
            //if combat is over
            return null;
        }
        return null;
    }

    /**
     * Queues and processes the player's selected attack when input is allowed.
     *
     * @param attack attack chosen by the player
     */
    public void queuePlayerAttack(final Attack attack) {
        if (currentState != CombatState.WAITING_FOR_INPUT)
            return;
        currentState = CombatState.PROCESSING;
        processTurn(attack, null);
        // reset state
        if (currentState == CombatState.PROCESSING) {
            currentState = CombatState.WAITING_FOR_INPUT;
        }
    }

    /**
     * Queues a player switch and processes the enemy response when applicable.
     *
     * @param newActiveBugemon Bugemon to send in
     */
    public void queuePlayerBugemonSwitch(final Bugemon newActiveBugemon) {
        if (currentState != CombatState.WAITING_FOR_INPUT && currentState != CombatState.WAITING_FOR_SWITCH)
            return;
        final boolean isForced = (currentState == CombatState.WAITING_FOR_SWITCH);
        currentState = CombatState.PROCESSING;
        final Bugemon oldActiveBugemon = playerTeam.getActiveBugemon();
        playerTeam.setActiveBugemon(newActiveBugemon);
        oldActiveBugemon.markCombatParticipation();
        newActiveBugemon.markCombatParticipation();
        logger.logSwitch(newActiveBugemon,oldActiveBugemon);
        if (!isForced) {
            // Enemy gets free hit on voluntary switch
            queueEnemyTurn();
        }
        // reset state
        if (currentState == CombatState.PROCESSING) {
            currentState = CombatState.WAITING_FOR_INPUT;
        }
    }

    /**
     * Ends combat immediately as a player flee action.
     */
    public void queuePlayerFlee() {
        currentState = CombatState.FINISHED;
        combatResult.setWinningTeam(enemyTeam);
        combatResult.setLosingTeam(playerTeam);
        logger.logFlee();
    }

    /**
     * Picks one random move from the attacker's move set.
     *
     * @param attacker Bugemon whose move set is used
     * @return randomly selected attack from the attacker's move set
     * @throws IllegalStateException if attacker is null or has no moves
     */
    public Attack pickRandomAttack(final Bugemon attacker) throws IllegalStateException {
        if (attacker == null) {
            throw new IllegalStateException("Impossible de choisir une attaque : l'attaquant est null");
        }
        final List<Attack> moveSet = attacker.getMoveSet();
        if (moveSet == null || moveSet.isEmpty()) {
            throw new IllegalStateException("Impossible de choisir une attaque : l'attaquant n'a pas de capacités.");
        }
        final int randomIndex = random.nextInt(moveSet.size());
        return moveSet.get(randomIndex);
    }

    /**
     * Queues the use of an inventory item for the player and processes the turn.
     *
     * @param object item to use
     */
    public void queuePlayerItem(GameObject object) {
        if (currentState != CombatState.WAITING_FOR_INPUT)
            return;

        currentState = CombatState.PROCESSING;

        processTurn(null, object); // attaque = null, item = non-null

        if (currentState == CombatState.PROCESSING) {
            currentState = CombatState.WAITING_FOR_INPUT;
        }
    }

    /**
     * Checks whether the combat result marks the player as winner.
     *
     * @return {@code true} if player team won
     */
    public boolean hasPlayerWon() {
        return combatResult.hasPlayerWon(playerTeam);
    }

    /**
     * Sets the inventory used during combat item actions.
     *
     * @param inventory inventory to use for the player
     */
    public void initializeInventory(final Inventory inventory) {
        this.playerInventory = inventory;
    }

    /**
     * Processes one full turn using player and enemy attacks.
     *
     * @param playerAttack attack selected by the player
     */
    private void processTurn(Attack playerAttack, GameObject playerItem) {
        effectProcessor.processStartTurnEffects();

        final Bugemon playerBugemon = playerTeam.getActiveBugemon();
        final Bugemon enemyBugemon = enemyTeam.getActiveBugemon();

        playerBugemon.markCombatParticipation();
        final Attack enemyAttack = pickRandomAttack(enemyBugemon);

        // Determine who attacks first using initiative
        final Bugemon first = getFirstToHit(playerBugemon, enemyBugemon);

        if (first == playerBugemon) {

            executePlayerAction(playerBugemon, enemyBugemon, playerAttack, playerItem);

            if (enemyBugemon.isAlive() && currentState != CombatState.FINISHED) {
                executeAttackLogic(enemyBugemon, playerBugemon, enemyAttack, true);
            }
        } else {
            logger.logInitiative(enemyBugemon,playerBugemon);
            executeAttackLogic(enemyBugemon, playerBugemon, enemyAttack, true);
            if (playerBugemon.isAlive() && currentState != CombatState.FINISHED) {
                executePlayerAction(playerBugemon, enemyBugemon, playerAttack, playerItem);
            }
        }
        effectProcessor.processEndTurnEffects();
    }


    private void executePlayerAction(Bugemon attacker, Bugemon defender, Attack attack, GameObject item) {
        if ((attack == null) == (item == null)) {
            throw new IllegalArgumentException("Action invalide");
        }
        if (attack != null) {
            executeAttackLogic(attacker, defender, attack, false);
            return;
        }

        if (item != null) {
            playerInventory.useGameObject(item, attacker, defender);

            logger.logItem(attacker,defender,item);
            logger.logEffect(attacker, defender, item.getEffect());
        }
    }

    /**
     * Executes one attack sequence and resolves knockout if needed.
     *
     * @param attacker             attacking Bugemon
     * @param defender             defending Bugemon
     * @param attack               attack being executed
     * @param defenderIsPlayerTeam whether defender belongs to player team
     */
    private void executeAttackLogic(Bugemon attacker, Bugemon defender, Attack attack, boolean defenderIsPlayerTeam) {
        final float multiplier = applyDamage(attacker, defender, attack, defenderIsPlayerTeam);

        Team attackerTeam = defenderIsPlayerTeam ? enemyTeam : playerTeam;
        Effect effect = attack.getEffect();
        if (effect != null) {
            effectProcessor.applyAttackEffect(effect, attacker, defender, attackerTeam);
            logger.logEffect(attacker, defender, effect);
        }
        logger.logEffectiveness(multiplier, attacker, defender);
        if (!defender.isAlive()) {
            resolveKnockout(attacker, defender, attack, defenderIsPlayerTeam);
        }
    }

    /**
     * Applies damage from an attack and logs the attack step.
     *
     * @param attacker attacking Bugemon
     * @param defender defending Bugemon
     * @param attack   attack used
     * @return type-effectiveness multiplier used by damage calculator
     */
    private float applyDamage(Bugemon attacker, Bugemon defender, Attack attack, boolean defenderIsPlayerTeam) {
        float typeMultiplier = 1.0f;
        int critBonus = 0;

        boolean isAttackerPlayer = !defenderIsPlayerTeam;

        if (isAttackerPlayer && passiveSkillService != null) {
            typeMultiplier = (float) passiveSkillService.getTypeDamageMultiplier(attack.getType());
            critBonus = passiveSkillService.getCriticalHitChanceBonus();

            LOG.log("A damage multiplier of " + typeMultiplier + " has been applied due to skill tree bonuses");
            LOG.log("A crit bonus of " + critBonus + " has been applied due to skill tree bonuses");
        }

        final DamageCalculator damageCalculator = new DamageCalculator(attacker, defender, attack, typeMultiplier, critBonus);
        final int damage = (int) damageCalculator.calculateDamage();
        defender.takeDamage(damage);

        logger.logAttack(attacker,defender,attack,damage);
        return damageCalculator.getMultiplier();
    }



    /**
     * Resets all stat modifications for both teams.
     * This method restores every Bugemon's stats to their base values,
     */
    private void resetAllStats() {
        for (Bugemon b : playerTeam.getMembers()) {
            b.resetStatToBase();
        }
        for (Bugemon b : enemyTeam.getMembers()) {
            b.resetStatToBase();
        }
    }

    /**
     * Logs a knockout and delegates post-KO state handling.
     *
     * @param attacker             attacking Bugemon
     * @param defender             knocked out Bugemon
     * @param attack               attack that caused the knockout
     * @param defenderIsPlayerTeam whether knocked out Bugemon is on player team
     */
    private void resolveKnockout(Bugemon attacker, Bugemon defender, Attack attack, boolean defenderIsPlayerTeam) {
        logger.logKO(attacker,defender);
        final Team losingTeam = defenderIsPlayerTeam ? playerTeam : enemyTeam;
        final Team winningTeam = defenderIsPlayerTeam ? enemyTeam : playerTeam;
        handleKnockout(winningTeam, losingTeam);
    }

    /**
     * Handles team state after a knockout by forcing switch or ending combat.
     *
     * @param winningTeam the team that caused the knockout
     * @param losingTeam  the team that lost the Bugemon
     */
    private void handleKnockout(Team winningTeam, Team losingTeam) {
        if (losingTeam.hasAliveBugemon()) {
            if (losingTeam == enemyTeam) {
                final Bugemon newBugemon = losingTeam.switchToRandomAlive();
                logger.logSwitch(newBugemon,null);
            } else {
                currentState = CombatState.WAITING_FOR_SWITCH;
                logger.logWaitingSwitch();
            }
        } else {
            finishCombat(winningTeam, losingTeam);
        }
    }

    /**
     * Marks combat as finished and queues END step.
     *
     * @param winningTeam team that wins combat
     * @param losingTeam  team that loses combat
     */
    private void finishCombat(Team winningTeam, Team losingTeam) {
        currentState = CombatState.FINISHED;

        resetAllStats();

        combatResult.setWinningTeam(winningTeam);
        combatResult.setLosingTeam(losingTeam);
        logger.logEnd(winningTeam == playerTeam);
    }

    /**
     * Executes the enemy's immediate turn when combat is still active.
     */
    private void queueEnemyTurn() {
        if (currentState == CombatState.FINISHED)
            return;
        final Bugemon enemyBugemon = enemyTeam.getActiveBugemon();
        final Bugemon playerBugemon = playerTeam.getActiveBugemon();
        final Attack attack = pickRandomAttack(enemyBugemon);
        executeAttackLogic(enemyBugemon, playerBugemon, attack, true);
    }

    /**
     * Checks whether combat has ended.
     *
     * @return {@code true} if combat state is finished
     */
    public boolean isCombatFinished() {
        return currentState == CombatState.FINISHED;
    }

    // Getters

    /**
     * Checks whether the player must choose a replacement Bugemon.
     *
     * @return {@code true} if waiting for forced switch
     */
    public boolean isWaitingForSwitch() {
        return currentState == CombatState.WAITING_FOR_SWITCH;
    }

    /**
     * Checks whether player actions can currently be queued.
     *
     * @return {@code true} if waiting for player input
     */
    public boolean isWaitingForInput() {
        return currentState == CombatState.WAITING_FOR_INPUT;
    }

    /**
     * Returns the current combat result container.
     *
     * @return combat result
     */
    public CombatResult getCombatResult() {
        return combatResult;
    }

    /**
     * Returns the player's team.
     *
     * @return player team
     */
    public Team getPlayerTeam() {
        return playerTeam;
    }

    /**
     * Replaces the player's team.
     *
     * @param playerTeam new player team
     */
    public void setPlayerTeam(Team playerTeam) {
        this.playerTeam = playerTeam;
    }

    /**
     * Returns the enemy team.
     *
     * @return enemy team
     */
    public Team getEnemyTeam() {
        return enemyTeam;
    }

    /**
     * Replaces the enemy team.
     *
     * @param enemyTeam new enemy team
     */
    public void setEnemyTeam(Team enemyTeam) {
        this.enemyTeam = enemyTeam;
    }

    // Setters

    /**
     * Returns the player's combat inventory.
     *
     * @return player inventory
     */
    public Inventory getPlayerInventory() {
        return playerInventory;
    }

    /**
     * Determines which Bugemon attacks first based on their initiative stat.
     *
     * @param playerBug active player Bugemon
     * @param enemyBug  active enemy Bugemon
     * @return the Bugemon that hits first
     */
    public Bugemon getFirstToHit(final Bugemon playerBug, final Bugemon enemyBug) {
        return (playerBug.getInitiative() >= enemyBug.getInitiative()) ? playerBug : enemyBug;
    }

    public void setPassiveSkillService(ulb.services.PassiveSkillService passiveSkillService) {
        this.passiveSkillService = passiveSkillService;
    }

    public enum CombatState {

        // Waiting for buttons
        WAITING_FOR_INPUT,
        // Logic running
        PROCESSING,
        // Bugemon died
        WAITING_FOR_SWITCH,
        // Combat over
        FINISHED
    }
}
