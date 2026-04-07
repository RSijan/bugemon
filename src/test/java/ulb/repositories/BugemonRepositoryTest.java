package ulb.repositories;

import org.junit.Before;
import org.junit.Test;
import ulb.models.bugemon.Bugemon;

import java.util.List;

import static org.junit.Assert.*;

public class BugemonRepositoryTest {

    private BugemonRepository repository;

    @Before
    public void setUp() {
        AttackRepository attackRepository = new AttackRepository();
        repository = new BugemonRepository(attackRepository);
    }

    @Test
    public void testFindAllReturnsNonEmptyList() {
        List<Bugemon> bugemons = repository.findAll();

        assertNotNull(bugemons);
        assertFalse("Bugedex should not be empty", bugemons.isEmpty());
    }

    @Test
    public void testFindAllContainsKnownBugemon() {
        List<Bugemon> bugemons = repository.findAll();

        boolean found = bugemons.stream()
                .anyMatch(b -> b.getName().equalsIgnoreCase("Florachu"));

        assertTrue("Florachu should exist in bugedex", found);
    }

    @Test
    public void testFlorachuIsDuplicated() {
        List<Bugemon> bugemons = repository.findAll();

        long count = bugemons.stream()
                .filter(b -> b.getName().equalsIgnoreCase("Florachu"))
                .count();

        assertEquals("Florachu should appear twice", 2, count);
    }

    @Test
    public void testBugemonHasAttacks() {
        List<Bugemon> bugemons = repository.findAll();

        Bugemon b = bugemons.get(0);

        assertFalse("Bugemon should have at least one attack",
                b.getMoveSet().isEmpty());
    }

    @Test
    public void testExistsByNameTrue() {
        assertTrue(repository.existsByName("Florachu"));
        assertTrue(repository.existsByName(" florachu "));
        assertTrue(repository.existsByName("FLORACHU"));
    }

    @Test
    public void testExistsByNameFalse() {
        assertFalse(repository.existsByName("Unknownmon"));
        assertFalse(repository.existsByName(null));
    }

    @Test(expected = Exception.class)
    public void testSaveDuplicateNameThrowsException() throws Exception {
        repository.save(
                "Florachu", // déjà existant
                ulb.models.Type.FLORA,
                100, 50, 50, 50,
                List.of(),
                "sprite.png",
                false
        );
    }
}