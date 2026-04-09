package ulb.repositories;

import org.junit.Test;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.attack.AttackEffect;
import ulb.models.attack.EffectType;
import ulb.models.attack.TargetType;
import ulb.repositories.AttackRepository;

import java.io.File;
import java.io.FileWriter;
import java.util.List;

import static org.junit.Assert.*;

public class AttackRepositoryTest {

    private final AttackRepository repo = new AttackRepository();

    private File createTempJson(String content) throws Exception {
        File tempFile = File.createTempFile("test", ".json");
        FileWriter writer = new FileWriter(tempFile);
        writer.write(content);
        writer.close();
        return tempFile;
    }

    @Test
    public void testParseSingleAttack() throws Exception {
        String json = "{ \"attaques\": [{ " +
                "\"id\":\"fouet_liane\", " +
                "\"nom\":\"Fouet-Liane\", " +
                "\"type\":\"Flora\", " +
                "\"puissance\":40, " +
                "\"effets\": [] }]}";

        File file = createTempJson(json);
        List<Attack> attacks = repo.findAll(file.toURI().toURL());

        assertEquals(1, attacks.size());

        Attack attack = attacks.get(0);
        assertEquals("fouet_liane", attack.getId());
        assertEquals("Fouet-Liane", attack.getName());
        assertEquals(Type.FLORA, attack.getType());
        assertEquals(40, attack.getPower());
        assertNotNull(attack.getEffect());
    }

    @Test
    public void testParseAttackEffectWithStatModifier() throws Exception {
        String json = "{ \"attaques\": [{ " +
                "\"id\":\"test\", \"nom\":\"Test\", \"type\":\"Flora\", \"puissance\":10," +
                "\"effets\": [{\"type\":\"stat_modifier\", \"cible\":\"adversaire\", \"stat\":\"defense\", \"duree\":\"permanent\"}] }]}";

        File file = createTempJson(json);
        List<Attack> attacks = repo.findAll(file.toURI().toURL());

        AttackEffect effect = attacks.get(0).getEffect();

        assertEquals(EffectType.STAT_MODIFIER, effect.getEffectType());
        assertEquals(TargetType.ENEMY, effect.getTargetType());
        assertEquals(0, effect.getDuration());
    }

    @Test
    public void testAttackWithoutEffectReturnsDefaultEffect() throws Exception {
        String json = "{ \"attaques\": [{ " +
                "\"id\":\"test\", \"nom\":\"Test\", \"type\":\"Flora\", \"puissance\":10, \"effets\": [] }]}";

        File file = createTempJson(json);
        List<Attack> attacks = repo.findAll(file.toURI().toURL());

        assertNotNull(attacks.get(0).getEffect());
    }

    @Test
    public void testUnknownEffectTypeFallback() throws Exception {
        String json = "{ \"attaques\": [{ " +
                "\"id\":\"test\", \"nom\":\"Test\", \"type\":\"Flora\", \"puissance\":10," +
                "\"effets\": [{\"type\":\"unknown\", \"cible\":\"adversaire\"}] }]}";

        File file = createTempJson(json);
        List<Attack> attacks = repo.findAll(file.toURI().toURL());

        assertEquals(EffectType.STAT_MODIFIER, attacks.get(0).getEffect().getEffectType());
    }

    @Test
    public void testUnknownTargetFallback() throws Exception {
        String json = "{ \"attaques\": [{ " +
                "\"id\":\"test\", \"nom\":\"Test\", \"type\":\"Flora\", \"puissance\":10," +
                "\"effets\": [{\"type\":\"stat_modifier\", \"cible\":\"unknown\"}] }]}";

        File file = createTempJson(json);
        List<Attack> attacks = repo.findAll(file.toURI().toURL());

        assertEquals(TargetType.ENEMY, attacks.get(0).getEffect().getTargetType());
    }

    @Test
    public void testInvalidJsonReturnsEmptyList() throws Exception {
        File file = createTempJson("invalid json");

        List<Attack> attacks = repo.findAll(file.toURI().toURL());

        assertTrue(attacks.isEmpty());
    }
}
