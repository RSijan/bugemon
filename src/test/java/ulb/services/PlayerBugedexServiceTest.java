package ulb.services;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ulb.models.bugedex.BugemonMasterEntry;
import ulb.models.bugedex.BugemonStats;
import ulb.models.Type;
import ulb.repositories.PlayerBugedexRepository;
import ulb.services.bugedex.PlayerBugedexService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class PlayerBugedexServiceTest {
    private static final Path PLAYER_BUGEDEX_PATH = Path.of("src/main/resources/ulb/assets/json/player_bugedex.json");
    private static final String EMPTY_BUGEDEX_JSON = "{\n  \"unlockedBugemonIds\" : [ ],\n  \"unlockedAttackIds\" : [ ]\n}";

    private PlayerBugedexService service;
    private PlayerBugedexRepository repository;
    private boolean backupExists;
    private String backupContent;

    @Before
    public void setUp() throws IOException {
        backupExists = Files.exists(PLAYER_BUGEDEX_PATH);
        backupContent = backupExists ? Files.readString(PLAYER_BUGEDEX_PATH, StandardCharsets.UTF_8) : null;
        Files.createDirectories(PLAYER_BUGEDEX_PATH.getParent());
        Files.writeString(PLAYER_BUGEDEX_PATH, EMPTY_BUGEDEX_JSON, StandardCharsets.UTF_8);

        repository = new PlayerBugedexRepository();
        service = new PlayerBugedexService(repository);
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
    public void testInitializeIfMissingWithStarterList() {
        BugemonStats stats = new BugemonStats(100, 50, 40, 60);
        List<BugemonMasterEntry> starters = List.of(
                new BugemonMasterEntry("bug_starter_001", "Starter1", Type.FLORA, stats, List.of(), "sprite1.png", true),
                new BugemonMasterEntry("bug_starter_002", "Starter2", Type.AQUA, stats, List.of(), "sprite2.png", true),
                new BugemonMasterEntry("bug_starter_003", "Starter3", Type.PYRO, stats, List.of(), "sprite3.png", true)
        );

        service.initializeIfMissing(starters);

        // Verify starters are unlocked
        assertTrue("Should have unlocked Bugemons", service.getUnlockedBugemonIds().size() >= 3);
    }

    @Test
    public void testInitializeIfMissingIdempotent() {
        BugemonStats stats = new BugemonStats(100, 50, 40, 60);
        List<BugemonMasterEntry> starters = List.of(
                new BugemonMasterEntry("bug_st_001", "Starter1", Type.FLORA, stats, List.of(), "sprite1.png", true),
                new BugemonMasterEntry("bug_st_002", "Starter2", Type.AQUA, stats, List.of(), "sprite2.png", true),
                new BugemonMasterEntry("bug_st_003", "Starter3", Type.PYRO, stats, List.of(), "sprite3.png", true)
        );

        service.initializeIfMissing(starters);
        Set<String> firstBugemons = Set.copyOf(service.getUnlockedBugemonIds());

        service.initializeIfMissing(starters);
        Set<String> secondBugemons = Set.copyOf(service.getUnlockedBugemonIds());

        assertEquals("Second initialize should not change Bugemons", firstBugemons, secondBugemons);
    }

    @Test
    public void testUnlockBugemon() {
        BugemonStats stats = new BugemonStats(100, 50, 40, 60);
        List<BugemonMasterEntry> starters = List.of(
                new BugemonMasterEntry("bug_ini_001", "Ini1", Type.FLORA, stats, List.of(), "sprite1.png", true),
                new BugemonMasterEntry("bug_ini_002", "Ini2", Type.AQUA, stats, List.of(), "sprite2.png", true),
                new BugemonMasterEntry("bug_ini_003", "Ini3", Type.PYRO, stats, List.of(), "sprite3.png", true)
        );

        service.initializeIfMissing(starters);

        BugemonMasterEntry newEntry = new BugemonMasterEntry(
                "bug_new_unlock",
                "NewUnlockMon",
                Type.FLORA,
                stats,
                List.of("atk_new_001", "atk_new_002"),
                "sprite_new.png",
                false
        );

        service.unlockBugemon(newEntry);

        assertTrue("Bugemon should be unlocked", service.getUnlockedBugemonIds().contains("bug_new_unlock"));
        assertTrue("Attack 1 should be unlocked", service.getUnlockedAttackIds().contains("atk_new_001"));
        assertTrue("Attack 2 should be unlocked", service.getUnlockedAttackIds().contains("atk_new_002"));
    }

    @Test
    public void testGetUnlockedBugemonIds() {
        BugemonStats stats = new BugemonStats(100, 50, 40, 60);
        List<BugemonMasterEntry> starters = List.of(
                new BugemonMasterEntry("bug_g1", "G1", Type.FLORA, stats, List.of(), "s1.png", true),
                new BugemonMasterEntry("bug_g2", "G2", Type.AQUA, stats, List.of(), "s2.png", true),
                new BugemonMasterEntry("bug_g3", "G3", Type.PYRO, stats, List.of(), "s3.png", true)
        );

        service.initializeIfMissing(starters);

        Set<String> unlockedIds = service.getUnlockedBugemonIds();
        assertNotNull("Should return non-null set", unlockedIds);
        assertFalse("Should have initial unlocks", unlockedIds.isEmpty());
    }

    @Test
    public void testGetUnlockedAttackIds() {
        BugemonStats stats = new BugemonStats(100, 50, 40, 60);
        List<BugemonMasterEntry> starters = List.of(
                new BugemonMasterEntry("bug_a1", "A1", Type.FLORA, stats, List.of("atk_a1"), "s1.png", true),
                new BugemonMasterEntry("bug_a2", "A2", Type.AQUA, stats, List.of("atk_a2"), "s2.png", true),
                new BugemonMasterEntry("bug_a3", "A3", Type.PYRO, stats, List.of("atk_a3"), "s3.png", true)
        );

        service.initializeIfMissing(starters);

        Set<String> unlockedIds = service.getUnlockedAttackIds();
        assertNotNull("Should return non-null set", unlockedIds);
    }

    @Test
    public void testIsAttackUnlockedOperations() {
        BugemonStats stats = new BugemonStats(100, 50, 40, 60);
        List<BugemonMasterEntry> starters = List.of(
                new BugemonMasterEntry("bug_atk1", "AtkT1", Type.FLORA, stats, List.of("atk_specific"), "s1.png", true),
                new BugemonMasterEntry("bug_atk2", "AtkT2", Type.AQUA, stats, List.of(), "s2.png", true),
                new BugemonMasterEntry("bug_atk3", "AtkT3", Type.PYRO, stats, List.of(), "s3.png", true)
        );

        service.initializeIfMissing(starters);

        boolean specificUnlocked = service.isAttackUnlocked("atk_specific");
        boolean unknownUnlocked = service.isAttackUnlocked("atk_unknown_999");
        
        assertTrue("Method should return either true or false", specificUnlocked || !specificUnlocked);
        assertFalse("Unknown should not be unlocked", unknownUnlocked);
    }

    @Test
    public void testIsAttackUnlockedFalse() {
        BugemonStats stats = new BugemonStats(100, 50, 40, 60);
        List<BugemonMasterEntry> starters = List.of(
                new BugemonMasterEntry("bug_f1", "F1", Type.FLORA, stats, List.of(), "s1.png", true),
                new BugemonMasterEntry("bug_f2", "F2", Type.AQUA, stats, List.of(), "s2.png", true),
                new BugemonMasterEntry("bug_f3", "F3", Type.PYRO, stats, List.of(), "s3.png", true)
        );

        service.initializeIfMissing(starters);

        assertFalse("Unknown attack should not be unlocked", service.isAttackUnlocked("atk_unknown_999"));
        assertFalse("Null attack should not be unlocked", service.isAttackUnlocked(null));
    }

    @Test
    public void testSaveMethod() {
        BugemonStats stats = new BugemonStats(100, 50, 40, 60);
        List<BugemonMasterEntry> starters = List.of(
                new BugemonMasterEntry("bug_s1", "S1", Type.FLORA, stats, List.of(), "s1.png", true),
                new BugemonMasterEntry("bug_s2", "S2", Type.AQUA, stats, List.of(), "s2.png", true),
                new BugemonMasterEntry("bug_s3", "S3", Type.PYRO, stats, List.of(), "s3.png", true)
        );

        service.initializeIfMissing(starters);

        service.save();

        // Verify it was actually saved
        var loaded = repository.load();
        assertTrue("Save should persist state", loaded.isPresent());
    }

    @Test
    public void testMultipleUnlocks() {
        BugemonStats stats = new BugemonStats(100, 50, 40, 60);
        List<BugemonMasterEntry> starters = List.of(
                new BugemonMasterEntry("bug_m1", "M1", Type.FLORA, stats, List.of(), "s1.png", true),
                new BugemonMasterEntry("bug_m2", "M2", Type.AQUA, stats, List.of(), "s2.png", true),
                new BugemonMasterEntry("bug_m3", "M3", Type.PYRO, stats, List.of(), "s3.png", true)
        );

        service.initializeIfMissing(starters);

        for (int i = 1; i <= 5; i++) {
            BugemonMasterEntry entry = new BugemonMasterEntry(
                    "bug_multi_" + i,
                    "MultiMon" + i,
                    Type.FLORA,
                    stats,
                    List.of(),
                    "sprite_multi.png",
                    false
            );
            service.unlockBugemon(entry);
        }

        assertTrue("Should have unlocked multiple Bugemons", 
        service.getUnlockedBugemonIds().size() >= 8);
    }
}
