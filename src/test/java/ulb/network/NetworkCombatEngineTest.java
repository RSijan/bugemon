package ulb.network;

import org.junit.Before;
import org.junit.Test;

import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;
import ulb.models.combat.CombatLogger;
import ulb.models.combat.EffectProcessor;
import ulb.models.combat.actions.AttackAction;
import ulb.models.combat.actions.CombatContext;
import ulb.models.team.Team;
import ulb.network.combat.NetworkCombatEngine;
import ulb.network.messages.dto.CombatStepDTO;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Temporary test to verify NetworkCombatEngine basic functionality.
 * Tests the flow of setting player actions and processing network rounds.
 */
public class NetworkCombatEngineTest {
    private NetworkCombatEngine engine;
    private Team playerTeam;
    private Team enemyTeam;
    private Bugemon playerBugemon;
    private Bugemon enemyBugemon;
    private Attack testAttack;

    @Before
    public void setUp() {
        engine = new NetworkCombatEngine(12345L);

        // Create teams
        playerTeam = new Team("Player");
        playerTeam.setPlayerId("player1");
        enemyTeam = new Team("Enemy");
        enemyTeam.setPlayerId("enemy1");

        playerBugemon = new Bugemon(new BugemonData("001", "TestBug1", 100, 15, 12, 8, Type.PYRO, "sprite1.png"));
        enemyBugemon = new Bugemon(new BugemonData("002", "TestBug2", 100, 15, 12, 8, Type.PYRO, "sprite2.png"));

        testAttack = new Attack("ATK01", "TestAttack", Type.PYRO, 20, null, "A test attack");

        try {
            playerBugemon.learnAttack(testAttack);
            enemyBugemon.learnAttack(testAttack);
        } catch (Exception e) {
            fail("Failed to teach attacks: " + e.getMessage());
        }

        playerTeam.addBugemon(playerBugemon);
        enemyTeam.addBugemon(enemyBugemon);

        engine.setPlayerTeam(playerTeam);
        engine.setEnemyTeam(enemyTeam);
    }

    @Test
    public void testInitialSetup() {
        assertNotNull(engine.getPlayerTeam());
        assertNotNull(engine.getEnemyTeam());
        assertEquals(playerBugemon, engine.getPlayerTeam().getActiveBugemon());
        assertEquals(enemyBugemon, engine.getEnemyTeam().getActiveBugemon());
    }

    @Test
    public void testBothActionsNotReadyInitially() {
        assertFalse(engine.areBothActionsReady());
    }

    @Test
    public void testSetPlayerActionMarksSingleActionReady() {
        CombatContext context = createCombatContext();
        AttackAction playerAction = new AttackAction(
                playerBugemon, enemyBugemon, testAttack,
                true, context, playerTeam
        );

        engine.setPlayerAction("player1", playerAction);
        assertFalse(engine.areBothActionsReady());
    }

    @Test
    public void testBothActionsReadyWhenBothSet() {
        CombatContext context = createCombatContext();
        AttackAction playerAction = new AttackAction(
                playerBugemon, enemyBugemon, testAttack,
                true, context, playerTeam
        );
        AttackAction enemyAction = new AttackAction(
                enemyBugemon, playerBugemon, testAttack,
                false, context, enemyTeam
        );

        engine.setPlayerAction("player1", playerAction);
        engine.setPlayerAction("enemy1", enemyAction);
        assertTrue(engine.areBothActionsReady());
    }

    @Test
    public void testProcessNetworkRound() {
        CombatContext context = createCombatContext();
        AttackAction playerAction = new AttackAction(
                playerBugemon, enemyBugemon, testAttack,
                true, context, playerTeam
        );
        AttackAction enemyAction = new AttackAction(
                enemyBugemon, playerBugemon, testAttack,
                false, context, enemyTeam
        );

        engine.setPlayerAction("player1", playerAction);
        engine.setPlayerAction("enemy1", enemyAction);
        assertTrue(engine.areBothActionsReady());

        engine.processNetworkRound();

        // After processing, actions should be reset
        assertFalse(engine.areBothActionsReady());

        // Get turn results as DTOs
        List<CombatStepDTO> results = engine.getTurnResultsAsDTO();
        assertNotNull(results);
        System.out.println("Turn results count: " + results.size());
        for (CombatStepDTO step : results) {
            System.out.println("  - " + step.getClass().getSimpleName());
        }
    }

    @Test(expected = IllegalStateException.class)
    public void testProcessNetworkRoundWithoutBothActionsThrows() {
        CombatContext context = createCombatContext();
        AttackAction playerAction = new AttackAction(
                playerBugemon, enemyBugemon, testAttack,
                true, context, playerTeam
        );

        engine.setPlayerAction("player1", playerAction);
        // Only one action set, should throw
        engine.processNetworkRound();
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetPlayerActionWithInvalidPlayerIdThrows() {
        CombatContext context = createCombatContext();
        AttackAction playerAction = new AttackAction(
                playerBugemon, enemyBugemon, testAttack,
                true, context, playerTeam
        );

        // Use invalid player ID
        engine.setPlayerAction("invalid_player_id", playerAction);
    }

    /**
     * Helper method to create a CombatContext for testing.
     * Accesses the engine's internal logger and effectProcessor to ensure consistency.
     */
    private CombatContext createCombatContext() {
        // We need to use reflection to access the protected fields
        try {
            java.lang.reflect.Field loggerField = engine.getClass().getSuperclass().getDeclaredField("logger");
            loggerField.setAccessible(true);
            CombatLogger logger = (CombatLogger) loggerField.get(engine);

            java.lang.reflect.Field effectProcessorField = engine.getClass().getSuperclass().getDeclaredField("effectProcessor");
            effectProcessorField.setAccessible(true);
            EffectProcessor effectProcessor = (EffectProcessor) effectProcessorField.get(engine);

            return new CombatContext(null, logger, effectProcessor);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to create CombatContext: " + e.getMessage());
            return null;
        }
    }
}
