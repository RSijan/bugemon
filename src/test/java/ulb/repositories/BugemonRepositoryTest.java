package ulb.repositories;

import org.junit.Before;
import org.junit.Test;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonCreationRequest;

import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class BugemonRepositoryTest {

    private BugemonRepository repository;

    @Before
    public void setUp() {

        AttackRepository attackRepository =
                mock(AttackRepository.class);

        when(attackRepository.findById(anyString()))
                .thenReturn(mock(Attack.class));

        repository =
                new BugemonRepository(attackRepository);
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
        repository.save(new BugemonCreationRequest(
                "Florachu", // déjà existant
                Type.FLORA,
                100, 50, 50, 50,
                List.of(),
                "sprite.png",
                false
        ));
    }
}