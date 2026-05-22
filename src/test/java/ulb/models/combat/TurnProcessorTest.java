package ulb.models.combat;

import org.junit.Before;
import org.junit.Test;
import ulb.models.Type;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;
import ulb.models.combat.actions.CombatAction;
import ulb.models.team.Team;

import java.util.ArrayDeque;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class TurnProcessorTest {

    EffectProcessor effectProcessor;
    CombatLogger logger;
    TeamCombatManager teamManager;
    TurnProcessor tp;

    @Before
    public void setUp() {
        logger = new CombatLogger(new ArrayDeque<>());
        teamManager = new TeamCombatManager(new Team("P1"), new Team("E1"), logger);
        effectProcessor = new EffectProcessor(new ArrayList<>(), new ArrayDeque<>());
        tp = new TurnProcessor(effectProcessor, logger, teamManager);

    }

    private Bugemon createBugemon(String name, int hp, int attack, int defense, int initiative, Type type) {
        return new Bugemon(new BugemonData("id", name, hp, attack, defense, initiative, type, name + ".png"));
    }

    @Test
    public void testInitiativeOrderFirstBugIsFaster() {
        Bugemon fastBug = createBugemon("FastBug", 50, 20, 15, 50, Type.PYRO);
        Bugemon slowBug = createBugemon("SlowBug", 40, 25, 10, 10, Type.AQUA);

        teamManager.getPlayerTeam().addBugemon(fastBug);
        teamManager.getPlayerTeam().setActiveBugemon(fastBug);

        teamManager.getEnemyTeam().addBugemon(slowBug);
        teamManager.getEnemyTeam().setActiveBugemon(slowBug);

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
    public void testInitiativeOrderEqualInitiativeFavorsPlayer() {
        Bugemon playerBug = createBugemon("PlayerBug", 50, 10, 10, 20, Type.PYRO);
        Bugemon enemyBug = createBugemon("EnemyBug", 50, 10, 10, 20, Type.AQUA);

        teamManager.getPlayerTeam().addBugemon(playerBug);
        teamManager.getPlayerTeam().setActiveBugemon(playerBug);

        teamManager.getEnemyTeam().addBugemon(enemyBug);
        teamManager.getEnemyTeam().setActiveBugemon(enemyBug);
        final boolean[] playerExecuted = {false};
        CombatAction playerAction = () -> playerExecuted[0] = true;
        CombatAction enemyAction = () -> {
            assertTrue("Le joueur doit attaquer en premier en cas d'égalité", playerExecuted[0]);
        };

        tp.processRound(playerAction, enemyAction, playerBug, enemyBug);
        assertTrue(playerExecuted[0]);
    }
    @Test
    public void testSecondActionNotExecutedIfTargetDies() {
        Bugemon playerBug = createBugemon("Player", 50, 10, 10, 20, Type.PYRO);
        Bugemon enemyBug = createBugemon("Enemy", 0, 10, 10, 10, Type.AQUA); // déjà mort

        teamManager.getPlayerTeam().addBugemon(playerBug);
        teamManager.getPlayerTeam().setActiveBugemon(playerBug);

        teamManager.getEnemyTeam().addBugemon(enemyBug);
        teamManager.getEnemyTeam().setActiveBugemon(enemyBug);

        final boolean[] secondExecuted = {false};

        CombatAction first = () -> {};
        CombatAction second = () -> secondExecuted[0] = true;

        tp.processRound(first, second, playerBug, enemyBug);

        assertFalse(secondExecuted[0]);
    }
}
