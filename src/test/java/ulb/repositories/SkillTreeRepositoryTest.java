package ulb.repositories;

import org.junit.Test;
import ulb.models.Type;
import ulb.models.effect.EffectType;
import ulb.models.effect.Stat;
import ulb.models.skilltree.Node;
import ulb.models.skilltree.NodeType;
import ulb.models.skills.BonusObjectSkill;
import ulb.models.skills.SkillType;
import ulb.models.skills.StatBonusSkill;
import ulb.models.skills.TypeMultiplierSkill;

import java.io.File;
import java.io.FileWriter;
import java.util.List;

import static org.junit.Assert.*;

public class SkillTreeRepositoryTest {

    private final SkillTreeRepository repo = new SkillTreeRepository();

    private File createTempJson(String content) throws Exception {
        File tempFile = File.createTempFile("test_skill_tree", ".json");
        FileWriter writer = new FileWriter(tempFile);
        writer.write(content);
        writer.close();
        return tempFile;
    }

    @Test
    public void testParseSingleNode() throws Exception {
        String json = "{ \"skill_tree\": { \"nodes\": [{ " +
                "\"id\":\"start\", " +
                "\"nom\":\"Départ\", " +
                "\"description\":\"Point de départ de l'arbre\", " +
                "\"cout\":0, " +
                "\"max_niveau\":1, " +
                "\"position\": {\"x\": 0, \"y\": 0}, " +
                "\"prerequis\": [], " +
                "\"deverrouille\": true, " +
                "\"effet\": null " +
                "}]}}";

        File file = createTempJson(json);
        List<Node> nodes = repo.parseFromFile(file.toURI().toURL());

        assertEquals(1, nodes.size());

        Node node = nodes.get(0);
        assertEquals("start", node.getId());
        assertEquals("Départ", node.getName());
        assertEquals("Point de départ de l'arbre", node.getDescription());
        assertEquals(0, node.getCost());
        assertEquals(1, node.getMaxLevel());
        assertEquals(0, node.getCoordinates().getX());
        assertEquals(0, node.getCoordinates().getY());
        assertTrue(node.isUnlocked());
        assertEquals(NodeType.ACTIVE, node.getState());
        assertNull(node.getEffect());
        assertNotNull(node.getPrerequisiteIds());
        assertTrue(node.getPrerequisiteIds().isEmpty());
    }

    @Test
    public void testParseLockedNodeWithEffect() throws Exception {
        String json = "{ \"skill_tree\": { \"nodes\": [{ " +
                "\"id\":\"hp_1\", " +
                "\"nom\":\"+10 HP\", " +
                "\"description\":\"Tous vos Bugémons commencent avec +10 HP maximum\", " +
                "\"cout\":1, " +
                "\"max_niveau\":3, " +
                "\"position\": {\"x\": -1, \"y\": 1}, " +
                "\"prerequis\": [\"start\"], " +
                "\"deverrouille\": false, " +
                "\"effet\": { \"type\": \"stat_bonus\", \"stat\": \"hp\", \"valeur\": 10 } " +
                "}]}}";

        File file = createTempJson(json);
        List<Node> nodes = repo.parseFromFile(file.toURI().toURL());

        assertEquals(1, nodes.size());

        Node node = nodes.get(0);
        assertEquals("hp_1", node.getId());
        assertEquals(1, node.getCost());
        assertEquals(3, node.getMaxLevel());
        assertEquals(-1, node.getCoordinates().getX());
        assertEquals(1, node.getCoordinates().getY());
        assertFalse(node.isUnlocked());
        assertEquals(NodeType.INACTIVE, node.getState());

        assertNotNull(node.getEffect());
        assertEquals(SkillType.STAT_BONUS, node.getEffect().getType());
        assertTrue(node.getEffect() instanceof StatBonusSkill);
        StatBonusSkill statSkill = (StatBonusSkill) node.getEffect();
        assertEquals(Stat.HP, statSkill.getTargetedStat());
        assertEquals(10, statSkill.getModifier());

        assertEquals(1, node.getPrerequisiteIds().size());
        assertEquals("start", node.getPrerequisiteIds().get(0));
    }

    @Test
    public void testParseOtherSkillTypes() throws Exception {
        String json = "{ \"skill_tree\": { \"nodes\": [" +
                "{ \"id\":\"type_1\", \"effet\": { \"type\": \"type_multiplicateur\", \"type_cible\": \"pyro\", \"valeur\": 1.2 } }, " +
                "{ \"id\":\"obj_1\", \"effet\": { \"type\": \"objets_bonus\", \"quantite\": 3, \"categorie\": \"soin\" } }" +
                "]}}";

        File file = createTempJson(json);
        List<Node> nodes = repo.parseFromFile(file.toURI().toURL());

        assertEquals(2, nodes.size());

        Node typeNode = nodes.get(0);
        assertNotNull(typeNode.getEffect());
        assertTrue(typeNode.getEffect() instanceof TypeMultiplierSkill);
        TypeMultiplierSkill typeSkill = (TypeMultiplierSkill) typeNode.getEffect();
        assertEquals(Type.PYRO, typeSkill.getTargetedType());
        assertEquals(1.2, typeSkill.getModifier(), 0.01);

        Node objNode = nodes.get(1);
        assertNotNull(objNode.getEffect());
        assertTrue(objNode.getEffect() instanceof BonusObjectSkill);
        BonusObjectSkill objSkill = (BonusObjectSkill) objNode.getEffect();
        assertEquals(3, objSkill.getQuantity());
        assertEquals(EffectType.HEAL, objSkill.getEffectType());
    }

    @Test
    public void testParseNodeWithMissingFields() throws Exception {
        String json = "{ \"skill_tree\": { \"nodes\": [{ " +
                "\"id\":\"minimal\"" +
                "}]}}";

        File file = createTempJson(json);
        List<Node> nodes = repo.parseFromFile(file.toURI().toURL());

        assertEquals(1, nodes.size());

        Node node = nodes.get(0);
        assertEquals("minimal", node.getId());
        assertEquals("", node.getName());
        assertEquals("", node.getDescription());
        assertEquals(0, node.getCost());
        assertEquals(1, node.getMaxLevel());
        assertEquals(0, node.getCoordinates().getX()); // Default position
        assertEquals(0, node.getCoordinates().getY());
        assertFalse(node.isUnlocked()); // Default boolean
        assertEquals(NodeType.INACTIVE, node.getState());
        assertNull(node.getEffect());
        assertNotNull(node.getPrerequisiteIds());
        assertTrue(node.getPrerequisiteIds().isEmpty());
    }

    @Test
    public void testInvalidJsonReturnsEmptyList() throws Exception {
        File file = createTempJson("invalid json");

        List<Node> nodes = repo.parseFromFile(file.toURI().toURL());

        assertTrue(nodes.isEmpty());
    }
}