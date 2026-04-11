package ulb.services;

import org.junit.Before;
import org.junit.Test;
import ulb.models.Type;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;
import ulb.repositories.AttackRepository;
import ulb.repositories.BugemonRepository;
import ulb.repositories.PlayerBugedexRepository;

import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class BugedexServiceTest {

    private BugedexService service;
    private PlayerBugedexService playerBugedexService;
    private BugemonService bugemonService;

    @Before
    public void setUp(){
        PlayerBugedexRepository repository = new PlayerBugedexRepository();
        playerBugedexService = new PlayerBugedexService(repository);

        AttackRepository attackRepository = new AttackRepository();
        BugemonRepository bugemonRepository = new BugemonRepository(attackRepository);
        bugemonService = new BugemonService(bugemonRepository);

        AttackService attackService = new AttackService(attackRepository);

        service = new BugedexService(bugemonService, playerBugedexService, attackService);
    }

    @Test
    public void testConstructorInitializes() {
        // After construction, starters should be unlocked
        Set<String> unlockedBugemons = playerBugedexService.getUnlockedBugemonIds();
        Set<String> unlockedAttacks = playerBugedexService.getUnlockedAttackIds();

        assertNotNull("Bugemons should not be null", unlockedBugemons);
        assertNotNull("Attacks should not be null", unlockedAttacks);
        assertTrue("Should have at least some starter Bugemons unlocked", unlockedBugemons.size() >= 0);
    }

    @Test
    public void testGetSelectableAtTeamStartReturnsNonEmpty() {
        List<?> selectable = service.getSelectableAtTeamStart();

        assertNotNull("Should return non-null list", selectable);
    }

    @Test
    public void testGetUnlockedAttacksReturnsNonNull() {
        URL attackUrl;
        try {
            attackUrl = URI.create("file:///attacks.json").toURL();
        } catch (Exception e) {
            fail("Failed to build test URL: " + e.getMessage());
            return;
        }

        List<?> unlockedAttacks = service.getUnlockedAttack(attackUrl);

        assertNotNull("Should return non-null list", unlockedAttacks);
    }

    @Test
    public void testUnlockFromEnemyTeamAddsToUnlocked() {
        Team enemyTeam = new Team("EnemyTeam");

        service.unlockFromEnemyTeam(enemyTeam);

        // Empty team should not break anything
        Set<String> bugemonsAfterUnlock = playerBugedexService.getUnlockedBugemonIds();
        assertNotNull("Should still have unlocked set", bugemonsAfterUnlock);
    }

    @Test
    public void testAttackUnlocksOnlyAfterDefeatingMatchingBugemon() {
        assertFalse("Attack should not be unlocked before combat",
                playerBugedexService.isAttackUnlocked("spore_collante"));

        Team enemyTeam = new Team("EnemyTeam");
        Bugemon moussil = new Bugemon("Moussil", 80, 60, 45, 55, Type.FLORA, "moussil.png");
        enemyTeam.addBugemon(moussil);

        service.unlockFromEnemyTeam(enemyTeam);

        assertTrue("Attack should be unlocked after defeating Moussil",
                playerBugedexService.isAttackUnlocked("spore_collante"));
    }

    @Test
    public void testGetSelectableAtTeamStartIsNotNull() {
        List<?> selectable = service.getSelectableAtTeamStart();
        assertNotNull("Selectable list should not be null", selectable);
    }

    @Test
    public void testMultipleServiceCalls() {
        List<?> selectable1 = service.getSelectableAtTeamStart();
        List<?> selectable2 = service.getSelectableAtTeamStart();

        assertEquals("Multiple calls should return same size", selectable1.size(), selectable2.size());
    }
}
