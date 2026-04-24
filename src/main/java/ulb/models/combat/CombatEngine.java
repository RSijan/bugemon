package ulb.models.combat;

import ulb.models.combat_actions.AttackAction;
import ulb.models.combat_actions.CombatAction;
import ulb.models.combat_actions.SwitchAction;
import ulb.models.combat_actions.UseItemAction;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.effect.Stat;
import ulb.models.gameobject.GameObject;
import ulb.models.gameobject.Inventory;
import ulb.models.team.Team;
import ulb.services.PassiveSkillService;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Random;


/**
 * Executes a turn-based combat between two teams.
 * The engine returns combat events as {@link CombatStep} objects.
 */
public class CombatEngine {
    private final Deque<CombatStep> pendingCombatSteps;
    private final CombatLogger logger;
    private final EffectProcessor effectProcessor;

    private final TeamCombatManager teamManager;
    private final TurnProcessor turnProcessor;
    private final EnemyAI enemyAI;

    private Inventory playerInventory;
    private PassiveSkillService passiveSkillService;
    private boolean combatStarted = false;

    public CombatEngine(final Random random) {
        this.pendingCombatSteps = new ArrayDeque<>();
        this.logger = new CombatLogger(pendingCombatSteps);
        this.effectProcessor = new EffectProcessor(new ArrayList<>(), pendingCombatSteps);

        Team playerTeam = new Team("playerTeam");
        Team enemyTeam  = new Team("enemyTeam");

        this.teamManager = new TeamCombatManager(playerTeam, enemyTeam, logger);
        this.turnProcessor = new TurnProcessor(effectProcessor, logger, teamManager);
        this.enemyAI = new EnemyAI(random);
        this.playerInventory = new Inventory();
    }

    public CombatEngine() {
        this(new Random());
    }

    /**
     * Applies initial passive skill bonuses to the player's team at the start of combat.
     * @param skillService The service providing the stat bonuses to apply.
     */
    public void initializeSkillTreeBonuses(PassiveSkillService skillService) {
        this.passiveSkillService = skillService;
        for (Bugemon b : teamManager.getPlayerTeam().getMembers()) {
            b.resetStatToBase();
            b.updateStatTemporarily(Stat.ATTACK, skillService.getStatBonus(Stat.ATTACK));
            b.updateStatTemporarily(Stat.DEFENSE, skillService.getStatBonus(Stat.DEFENSE));
            b.updateStatTemporarily(Stat.INITIATIVE, skillService.getStatBonus(Stat.INITIATIVE));
        }
    }

    /**
     * Retrieves the next pending combat step to be processed and displayed by the UI.
     * @return The next CombatStep, or null if the queue is empty.
     */
    public CombatStep nextStep() {
        if (!combatStarted && teamManager.getEnemyTeam().getActiveBugemon() != null) {
            combatStarted = true;
            logger.logStart(teamManager.getEnemyTeam());
        }
        if (!pendingCombatSteps.isEmpty()) {
            return pendingCombatSteps.pollFirst();
        }
        return null;
    }

    /**
     * Queues and processes a player's attack action for the current turn.
     * @param attack The attack chosen by the player.
     */
    public void queuePlayerAttack(final Attack attack) {
        if (teamManager.getState() != TeamCombatManager.CombatState.WAITING_FOR_INPUT) return;

        teamManager.setState(TeamCombatManager.CombatState.PROCESSING);

        CombatAction playerAction = new AttackAction(
                teamManager.getPlayerTeam().getActiveBugemon(),
                teamManager.getEnemyTeam().getActiveBugemon(),
                attack, true, passiveSkillService, logger, effectProcessor, teamManager.getPlayerTeam()
        );

        processRound(playerAction);
    }

    /**
     * Queues and processes the player's use of an inventory item for the current turn.
     * @param object The item selected from the inventory.
     */
    public void queuePlayerItem(GameObject object) {
        if (teamManager.getState() != TeamCombatManager.CombatState.WAITING_FOR_INPUT) return;

        teamManager.setState(TeamCombatManager.CombatState.PROCESSING);

        CombatAction playerAction = new UseItemAction(
                playerInventory, object,
                teamManager.getPlayerTeam().getActiveBugemon(),
                teamManager.getEnemyTeam().getActiveBugemon(), logger
        );

        processRound(playerAction);
    }

    /**
     * Queues and processes the player's request to switch their active Bugemon.
     * Handles both voluntary switches (using a turn) and forced switches (after a knockout).
     * @param newActiveBugemon The Bugemon entering the field.
     */
    public void queuePlayerBugemonSwitch(final Bugemon newActiveBugemon) {
        TeamCombatManager.CombatState state = teamManager.getState();
        if (state != TeamCombatManager.CombatState.WAITING_FOR_INPUT && state != TeamCombatManager.CombatState.WAITING_FOR_SWITCH) return;

        boolean isForced = (state == TeamCombatManager.CombatState.WAITING_FOR_SWITCH);
        teamManager.setState(TeamCombatManager.CombatState.PROCESSING);

        CombatAction switchAction = new SwitchAction(teamManager.getPlayerTeam(), newActiveBugemon, logger);
        switchAction.process();

        if (!isForced) {
            // Enemy has a free hit if the switch is voluntary
            CombatAction enemyAction = enemyAI.decideAction(
                    teamManager.getEnemyTeam(), teamManager.getPlayerTeam(), passiveSkillService, logger, effectProcessor
            );
            enemyAction.process();
            teamManager.checkCasualties();
        }

        if (teamManager.getState() == TeamCombatManager.CombatState.PROCESSING) {
            teamManager.setState(TeamCombatManager.CombatState.WAITING_FOR_INPUT);
        }
    }

    /**
     * Ends the combat immediately with the player fleeing and the enemy winning by default.
     */
    public void queuePlayerFlee() {
        teamManager.finishCombat(teamManager.getEnemyTeam(), teamManager.getPlayerTeam());
        logger.logFlee();
    }

    /**
     * Internal method that retrieves the enemy's decision and delegates the round execution to the TurnProcessor.
     * @param playerAction The action already chosen and encapsulated for the player.
     */
    private void processRound(CombatAction playerAction) {
        CombatAction enemyAction = enemyAI.decideAction(
                teamManager.getEnemyTeam(), teamManager.getPlayerTeam(), passiveSkillService, logger, effectProcessor
        );

        turnProcessor.processRound(
                playerAction, enemyAction,
                teamManager.getPlayerTeam().getActiveBugemon(),
                teamManager.getEnemyTeam().getActiveBugemon()
        );

        if (teamManager.getState() == TeamCombatManager.CombatState.PROCESSING) {
            teamManager.setState(TeamCombatManager.CombatState.WAITING_FOR_INPUT);
        }
    }

    public boolean hasPlayerWon() { return teamManager.getCombatResult().hasPlayerWon(teamManager.getPlayerTeam()); }
    public boolean isCombatFinished() { return teamManager.isCombatFinished(); }
    public boolean isWaitingForSwitch() { return teamManager.getState() == TeamCombatManager.CombatState.WAITING_FOR_SWITCH; }
    public boolean isWaitingForInput() { return teamManager.getState() == TeamCombatManager.CombatState.WAITING_FOR_INPUT; }

    public CombatResult getCombatResult() { return teamManager.getCombatResult(); }
    public Team getPlayerTeam() { return teamManager.getPlayerTeam(); }
    public void setPlayerTeam(Team playerTeam) { teamManager.setPlayerTeam(playerTeam); }
    public Team getEnemyTeam() { return teamManager.getEnemyTeam(); }
    public void setEnemyTeam(Team enemyTeam) { teamManager.setEnemyTeam(enemyTeam); }
    public Inventory getPlayerInventory() { return playerInventory; }
    public void initializeInventory(final Inventory inventory) { this.playerInventory = inventory; }
    public void setPassiveSkillService(PassiveSkillService passiveSkillService) { this.passiveSkillService = passiveSkillService; }
}