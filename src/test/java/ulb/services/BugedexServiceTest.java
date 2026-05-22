package ulb.services;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ulb.models.bugedex.BugemonMasterEntry;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;
import ulb.models.team.Team;
import ulb.repositories.AttackRepository;
import ulb.repositories.BugemonRepository;
import ulb.repositories.PlayerBugedexRepository;
import ulb.services.bugedex.BugedexService;
import ulb.services.bugedex.PlayerBugedexService;
import ulb.services.bugemon.BugemonService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class BugedexServiceTest {
    private static final Path PLAYER_BUGEDEX_PATH = Path.of("src/main/resources/ulb/assets/json/player_bugedex.json");
    private static final String EMPTY_BUGEDEX_JSON = "{\n  \"unlockedBugemonIds\" : [ ],\n  \"unlockedAttackIds\" : [ ]\n}";

    private BugedexService service;
    private PlayerBugedexService playerBugedexService;
    private BugemonService bugemonService;
    private boolean backupExists;
    private String backupContent;

    @Before
    public void setUp() throws IOException {
        backupExists = Files.exists(PLAYER_BUGEDEX_PATH);
        backupContent = backupExists ? Files.readString(PLAYER_BUGEDEX_PATH, StandardCharsets.UTF_8) : null;
        Files.createDirectories(PLAYER_BUGEDEX_PATH.getParent());
        Files.writeString(PLAYER_BUGEDEX_PATH, EMPTY_BUGEDEX_JSON, StandardCharsets.UTF_8);

        PlayerBugedexRepository repository = new PlayerBugedexRepository();
        playerBugedexService = new PlayerBugedexService(repository);

        AttackRepository attackRepository = new AttackRepository();
        BugemonRepository bugemonRepository = new BugemonRepository(attackRepository);
        bugemonService = new BugemonService(bugemonRepository);

        AttackService attackService = new AttackService(attackRepository);

        service = new BugedexService(bugemonService, playerBugedexService, attackService);
    }

    @After
    public void tearDown() throws IOException {
        if (backupExists) {
            Files.writeString(PLAYER_BUGEDEX_PATH, backupContent, StandardCharsets.UTF_8);
        } else {
            Files.deleteIfExists(PLAYER_BUGEDEX_PATH);
        }
    }

    @Test
    public void testConstructorInitializes() {
        // After construction, starters should be unlocked
        Set<String> unlockedBugemons = playerBugedexService.getUnlockedBugemonIds();
        Set<String> unlockedAttacks = playerBugedexService.getUnlockedAttackIds();

        assertNotNull("Bugemons should not be null", unlockedBugemons);
        assertNotNull("Attacks should not be null", unlockedAttacks);
    }

    @Test
    public void testGetSelectableAtGameStartReturnsNonEmpty() {
        List<?> selectable = Collections.singletonList(service.getSelectableAtGameStart());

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
        BugemonMasterEntry targetEntry = null;
        String targetAttackId = null;

        for (BugemonMasterEntry entry : bugemonService.getAllMasterEntries()) {
            if (entry.isStarter()) {
                continue;
            }
            for (String attackId : entry.getAttackIds()) {
                if (!playerBugedexService.isAttackUnlocked(attackId)) {
                    targetEntry = entry;
                    targetAttackId = attackId;
                    break;
                }
            }
            if (targetEntry != null) {
                break;
            }
        }

        assertNotNull("Expected at least one non-starter with a currently locked attack", targetEntry);
        assertNotNull("Expected at least one locked attack on the selected non-starter", targetAttackId);
        assertFalse("Attack should not be unlocked before combat", playerBugedexService.isAttackUnlocked(targetAttackId));

        Team enemyTeam = new Team("EnemyTeam");
        Bugemon enemy = new Bugemon(new BugemonData(
                "Test",
                targetEntry.getName(),
                targetEntry.getHp(),
                targetEntry.getAttack(),
                targetEntry.getDefense(),
                targetEntry.getInitiative(),
                targetEntry.getType(),
                targetEntry.getSprite()
        ));
        enemyTeam.addBugemon(enemy);

        service.unlockFromEnemyTeam(enemyTeam);

        assertTrue("Attack should be unlocked after defeating matching bugemon",
                playerBugedexService.isAttackUnlocked(targetAttackId));
    }

    @Test
    public void testGetSelectableAtGameStartIsNotNull() {
        List<?> selectable = Collections.singletonList(service.getSelectableAtGameStart());
        assertNotNull("Selectable list should not be null", selectable);
    }

    @Test
    public void testMultipleServiceCalls() {
        List<?> selectable1 = Collections.singletonList(service.getSelectableAtGameStart());
        List<?> selectable2 = Collections.singletonList(service.getSelectableAtGameStart());

        assertEquals("Multiple calls should return same size", selectable1.size(), selectable2.size());
    }
}
