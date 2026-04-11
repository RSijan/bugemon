package ulb.repositories;

import org.junit.Before;
import org.junit.Test;
import ulb.models.bugedex.PlayerBugedex;

import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;

public class PlayerBugedexRepositoryTest {

    private PlayerBugedexRepository repository;

    @Before
    public void setUp(){
        repository = new PlayerBugedexRepository();
    }

    @Test
    public void testLoadReturnsOptional() {
        Optional<PlayerBugedex> result = repository.load();

        assertNotNull("Should return Optional", result);
    }

    @Test
    public void testLoadReturnsEmptyOrPresentOptional() {
        Optional<PlayerBugedex> result = repository.load();

        // Can be either empty (no file yet) or present (file exists)
        assertNotNull("Should never be null", result);
    }

    @Test
    public void testSaveCreatesOrUpdatesFile() {
        PlayerBugedex bugedex = new PlayerBugedex(Set.of("bug_001"), Set.of("atk_001"));

        repository.save(bugedex);

        Optional<PlayerBugedex> loaded = repository.load();
        assertTrue("Should load after save", loaded.isPresent());
    }

    @Test
    public void testSaveAndLoad() {
        Set<String> bugemons = Set.of("bug_001", "bug_002");
        Set<String> attacks = Set.of("atk_001", "atk_002", "atk_003");
        PlayerBugedex original = new PlayerBugedex(bugemons, attacks);

        repository.save(original);
        Optional<PlayerBugedex> loaded = repository.load();

        assertTrue("Should load successfully", loaded.isPresent());
        assertEquals(bugemons, loaded.get().getUnlockedBugemonIds());
        assertEquals(attacks, loaded.get().getUnlockedAttackIds());
    }

    @Test
    public void testSaveEmptyBugedex() {
        PlayerBugedex empty = new PlayerBugedex();

        repository.save(empty);
        Optional<PlayerBugedex> loaded = repository.load();

        assertTrue("Should load empty bugedex", loaded.isPresent());
        assertTrue("Bugemons should be empty", loaded.get().getUnlockedBugemonIds().isEmpty());
        assertTrue("Attacks should be empty", loaded.get().getUnlockedAttackIds().isEmpty());
    }

    @Test
    public void testOverwritePreviousSave() {
        PlayerBugedex first = new PlayerBugedex(Set.of("bug_001"), Set.of());
        repository.save(first);

        PlayerBugedex second = new PlayerBugedex(Set.of("bug_001", "bug_002"), Set.of("atk_001"));
        repository.save(second);

        Optional<PlayerBugedex> loaded = repository.load();
        assertTrue("Should contain second save", loaded.get().isBugemonUnlocked("bug_002"));
    }

    @Test
    public void testLargeBugedex() {
        Set<String> bugemons = Set.of("bug_001", "bug_002", "bug_003", "bug_004", "bug_005");
        Set<String> attacks = Set.of("atk_001", "atk_002", "atk_003", "atk_004", "atk_005", "atk_006", "atk_007");
        PlayerBugedex bugedex = new PlayerBugedex(bugemons, attacks);

        repository.save(bugedex);
        Optional<PlayerBugedex> loaded = repository.load();

        assertTrue(loaded.isPresent());
        assertEquals(5, loaded.get().getUnlockedBugemonIds().size());
        assertEquals(7, loaded.get().getUnlockedAttackIds().size());
    }
}
