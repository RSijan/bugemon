package ulb.models.combat;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import ulb.exceptions.MoveSetFullException;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;
import ulb.models.combat_actions.CombatAction;
import ulb.models.team.Team;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Random;

import static org.junit.Assert.*;

public class CombatEngineTest {
    private CombatEngine testAutoCombat;
    private EnemyAI testEnemyAI;
    private CombatLogger testLogger;
    private TeamCombatManager testTeamManager;

    @Before
    public void setUp() {
        testAutoCombat = new CombatEngine();
        testEnemyAI = new EnemyAI(new Random());
        testLogger = new CombatLogger(new ArrayDeque<>());
        testTeamManager = new TeamCombatManager(new Team("P1"), new Team("E1"), testLogger);
    }

    private Bugemon createBugemon(String id, String name, int hp, int attack, int defense, int initiative, Type type, String imagePath) {
        return new Bugemon(new BugemonData(id, name, hp, attack, defense, initiative, type, imagePath));
    }

    @Test
    public void testIsCombatFinishedInitially() {
        assertFalse("The combat should not be finished at start", testAutoCombat.isCombatFinished());
    }

    @Test
    public void testGetCombatResult() {
        CombatResult result = testAutoCombat.getCombatResult();
        assertNull("Winning team should be null before combat ends", result.getWinningTeam());
        assertNull("Losing team should be null before combat ends", result.getLosingTeam());
    }

    @Test
    public void testQueuePlayerFleeEndsCombat() {
        testAutoCombat.queuePlayerFlee();

        assertTrue(testAutoCombat.isCombatFinished());
        assertNotNull(testAutoCombat.getCombatResult().getWinningTeam());
    }

    @Test
    public void testSetPlayerAndEnemyTeamTogether() {
        Team player = new Team("P1");
        Team enemy = new Team("E1");

        testAutoCombat.setPlayerTeam(player);
        testAutoCombat.setEnemyTeam(enemy);

        assertSame("Player team should be updated", player, testAutoCombat.getPlayerTeam());
        assertSame("Enemy team should be updated", enemy, testAutoCombat.getEnemyTeam());
    }

    @Test
    public void testLearnAttackThrowsWhenMoveSetFull() throws MoveSetFullException {
        Bugemon attacker = createBugemon("test", "FullMovesMon", 100, 20, 20, 20, Type.LITHO, "test_path.png");
        attacker.learnAttack(new Attack("attack1", "Attack1", Type.LITHO, 10, null, ""));
        attacker.learnAttack(new Attack("attack2", "Attack2", Type.LITHO, 20, null, ""));
        attacker.learnAttack(new Attack("attack3", "Attack3", Type.LITHO, 30, null, ""));

        MoveSetFullException e = assertThrows(MoveSetFullException.class, () -> attacker.learnAttack(
                new Attack("attack4", "Attack4", Type.LITHO, 40, null, ""))
        );
        assertTrue(e.getMessage().contains("limit of moves"));
    }

    @Test
    public void testEnemyAIDecideActionNullAttackerThrows() {
        Team enemyTeam = new Team("Enemy");
        // Aucun Bugemon actif n'a été défini pour l'équipe ennemie

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> testEnemyAI.decideAction(enemyTeam, new Team("Player"), null, testLogger, null));

        assertTrue(e.getMessage().contains("L'attaquant est null"));
    }

    @Test
    public void testEnemyAIDecideActionNoMovesThrows() {
        Team enemyTeam = new Team("Enemy");
        Bugemon attacker = createBugemon("test", "NoMovesMon", 100, 20, 20, 20, Type.PYRO, "test_path.png");
        enemyTeam.addBugemon(attacker);
        enemyTeam.setActiveBugemon(attacker);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> testEnemyAI.decideAction(enemyTeam, new Team("Player"), null, testLogger, null));

        assertTrue(e.getMessage().contains("n'a pas de capacités"));
    }

    @Test
    public void testEnemyAIDecideActionSingleMoveSuccess() throws MoveSetFullException {
        Team enemyTeam = new Team("Enemy");
        Bugemon attacker = createBugemon("test", "Bugikarp", 100, 20, 20, 20, Type.AQUA, "BugiKarp.png");
        Attack onlyAttack = new Attack("splash", "Splash", Type.AQUA, 1, null, "");
        attacker.learnAttack(onlyAttack);

        enemyTeam.addBugemon(attacker);
        enemyTeam.setActiveBugemon(attacker);

        Team playerTeam = new Team("Player");
        Bugemon defender = createBugemon("target", "Target", 100, 10, 10, 10, Type.PYRO, "");

        playerTeam.addBugemon(defender);
        playerTeam.setActiveBugemon(defender);

        CombatAction action = testEnemyAI.decideAction(enemyTeam, playerTeam, null, testLogger, null);
        assertNotNull("L'action ne doit pas être nulle", action);
    }

    @Test
    public void testTurnProcessorInitiativeOrderFirstBugIsFaster() {
        Bugemon fastBug = createBugemon("test1", "FastBug", 50, 20, 15, 50, Type.PYRO, "first.png");
        Bugemon slowBug = createBugemon("test2", "SlowBug", 40, 25, 10, 10, Type.AQUA, "second.png");

        testTeamManager.getPlayerTeam().addBugemon(fastBug);
        testTeamManager.getPlayerTeam().setActiveBugemon(fastBug);

        testTeamManager.getEnemyTeam().addBugemon(slowBug);
        testTeamManager.getEnemyTeam().setActiveBugemon(slowBug);

        EffectProcessor mockEffectProcessor = new EffectProcessor(new ArrayList<>(), new ArrayDeque<>());
        TurnProcessor tp = new TurnProcessor(mockEffectProcessor, testLogger, testTeamManager);

        final boolean[] executedFirst = {false};
        final boolean[] executedSecond = {false};

        CombatAction fastAction = () -> executedFirst[0] = true;
        CombatAction slowAction = () -> {
            if (executedFirst[0]) executedSecond[0] = true;
        };

        tp.processRound(fastAction, slowAction, fastBug, slowBug);

        assertTrue("L'action du Bugemon le plus rapide doit s'exécuter en premier", executedFirst[0]);
        assertTrue("L'action du Bugemon le plus lent doit s'exécuter en second", executedSecond[0]);
    }

    @Test
    public void testTurnProcessorInitiativeOrderEqualInitiativeFavorsPlayer() {
        Bugemon playerBug = createBugemon("a", "PlayerBug", 50, 10, 10, 20, Type.PYRO, "a.png");
        Bugemon enemyBug = createBugemon("b", "EnemyBug", 50, 10, 10, 20, Type.AQUA, "b.png");

        testTeamManager.getPlayerTeam().addBugemon(playerBug);
        testTeamManager.getPlayerTeam().setActiveBugemon(playerBug);

        testTeamManager.getEnemyTeam().addBugemon(enemyBug);
        testTeamManager.getEnemyTeam().setActiveBugemon(enemyBug);

        EffectProcessor mockEffectProcessor = new EffectProcessor(new ArrayList<>(), new ArrayDeque<>());
        TurnProcessor tp = new TurnProcessor(mockEffectProcessor, testLogger, testTeamManager);

        final boolean[] playerExecuted = {false};
        CombatAction playerAction = () -> playerExecuted[0] = true;
        CombatAction enemyAction = () -> {
            assertTrue("Le joueur doit attaquer en premier en cas d'égalité", playerExecuted[0]);
        };

        tp.processRound(playerAction, enemyAction, playerBug, enemyBug);
        assertTrue(playerExecuted[0]);
    }
}