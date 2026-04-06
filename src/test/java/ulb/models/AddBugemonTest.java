package ulb.models;

import org.junit.Test;
import ulb.exceptions.BugemonNameUsedException;
import ulb.models.attack.Attack;
import ulb.models.attack.AttackEffect;
import ulb.models.bugemon.Bugemon;
import ulb.repositories.AttackRepository;
import ulb.repositories.BugemonRepository;
import ulb.services.BugemonService;
import org.junit.After;
import org.junit.Before;

import java.io.IOException;
import java.nio.file.StandardCopyOption;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class AddBugemonTest {

    private static final String FILE_PATH = "src/main/resources/ulb/assets/json/bugemons.json";
    private static final String BACKUP_PATH = "src/main/resources/ulb/assets/json/bugemons_backup.json";
    private final BugemonService bugemonService = new BugemonService(new BugemonRepository(new AttackRepository()));

    @Before
    public void backupJson() throws IOException {
        Files.copy(Paths.get(FILE_PATH), Paths.get(BACKUP_PATH), StandardCopyOption.REPLACE_EXISTING);
    }

    @After
    public void restoreJson() throws IOException {
        Files.copy(Paths.get(BACKUP_PATH), Paths.get(FILE_PATH), StandardCopyOption.REPLACE_EXISTING);
        Files.deleteIfExists(Paths.get(BACKUP_PATH));
    }

    /**
     * Verifies that a newly created Bugemon can be found in the bugedex after saving it.
     */
    @Test
    public void canFoundNewBugemonAfterCreation() throws IOException, BugemonNameUsedException {
        Attack attack = new Attack("fouet liane","Fouet Liane", 40, Type.FLORA, new AttackEffect());
        bugemonService.saveBugemon("TestStarter", Type.FLORA, 100, 50, 40, 30,
                List.of(attack),
                "src/main/resources/ulb/assets/png/florachu.png", true);

        List<Bugemon> bugedex = bugemonService.getBugedex();
        boolean found = bugedex.stream().anyMatch(b -> b.getName().equals("TestStarter"));
        assertTrue(found);
    }

    /**
     * Verifies that the attacks are correctly saved in the JSON file.
     * Attack names should be converted to snake_case (e.g. "Fouet Liane" -> "fouet_liane").
     */
    @Test
    public void checkingAttacks() throws BugemonNameUsedException, IOException {
        Attack attack1 = new Attack("attaque 1","Attaque 1", 40, Type.FLORA, new AttackEffect());
        Attack attack2 = new Attack("attaque 2","Attaque 2", 50, Type.PYRO, new AttackEffect());
        Attack attack3 = new Attack("attaque 3","Attaque 3", 60, Type.LITHO, new AttackEffect());

        bugemonService.saveBugemon("TestMon3Attaques", Type.FLORA, 100, 50, 40, 30,
                List.of(attack1, attack2, attack3),
                "src/main/resources/ulb/assets/png/florachu.png", false);

        String content = new String(Files.readAllBytes(Paths.get(FILE_PATH)));
        assertTrue(content.contains("\"attaque_1\""));
        assertTrue(content.contains("\"attaque_2\""));
        assertTrue(content.contains("\"attaque_3\""));
    }

    /**
     * Verifies that the bugedex size increases by exactly 1 after saving a new Bugemon.
     */
    @Test
    public void sizeIncreasingAfterSaveBugemon() throws BugemonNameUsedException, IOException {
        Attack attack = new Attack("kaméhaméha","Kaméhaméha", 1000, Type.PYRO, new AttackEffect());

        int sizeBefore = bugemonService.getBugedex().size();

        bugemonService.saveBugemon("Gogeta", Type.PYRO, 100, 100, 100, 100,
                List.of(attack),
                "src/main/resources/ulb/assets/png/florachu.png", false);

        int sizeAfter = bugemonService.getBugedex().size();

        assertEquals(sizeAfter, sizeBefore + 1);
    }

    /**
     * Verifies that two Bugemons saved consecutively are both present in the bugedex.
     */
    @Test
    public void saveBugemon_deuxBugemonsALaSuite() throws BugemonNameUsedException, IOException {
        Attack attack = new Attack("fouet liane","Fouet Liane", 40, Type.FLORA, new AttackEffect());

        bugemonService.saveBugemon("TestMonA", Type.FLORA, 100, 50, 40, 30,
                List.of(attack),
                "src/main/resources/ulb/assets/png/florachu.png", false);

        bugemonService.saveBugemon("TestMonB", Type.PYRO, 80, 60, 35, 55,
                List.of(attack),
                "src/main/resources/ulb/assets/png/exceflam.png", false);

        List<Bugemon> bugedex = bugemonService.getBugedex();
        boolean foundA = bugedex.stream().anyMatch(b -> b.getName().equals("TestMonA"));
        boolean foundB = bugedex.stream().anyMatch(b -> b.getName().equals("TestMonB"));

        assertTrue(foundA);
        assertTrue(foundB);
    }

    /**
     * Verifies that adding the same Bugemon twice throws an exception.
     */
    @Test(expected = Exception.class)
    public void saveBugemon_ajouterDeuxFoisLeMeme() throws BugemonNameUsedException, IOException {
        Attack attack = new Attack("fouet liane","Fouet Liane", 40, Type.FLORA, new AttackEffect());

        bugemonService.saveBugemon("TestMonDouble", Type.FLORA, 100, 50, 40, 30,
                List.of(attack),
                "src/main/resources/ulb/assets/png/florachu.png", false);

        bugemonService.saveBugemon("TestMonDouble", Type.FLORA, 100, 50, 40, 30,
                List.of(attack),
                "src/main/resources/ulb/assets/png/florachu.png", false);
    }
}