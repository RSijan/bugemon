package ulb.repositories;

import org.junit.Test;
import ulb.models.GameObject;
import ulb.models.attack.EffectType;
import ulb.models.attack.Stat;

import java.io.File;
import java.io.FileWriter;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class GameObjectRepositoryTest {
        private final GameObjectRepository gameObjectRepository = new GameObjectRepository();

    private File createTempJson(String content) throws Exception {
        File tempFile = File.createTempFile("test", ".json");
        FileWriter writer = new FileWriter(tempFile);
        writer.write(content);
        writer.close();
        return tempFile;
    }

    // ------------------------
    // Tests parseGameObjects
    // ------------------------

    @Test
    public void testInvalidJsonReturnsEmptyMap() throws Exception {
        File file = createTempJson("invalid json");

        Map<String, GameObject> objects =
                gameObjectRepository.findAll(file.toURI().toURL());

        assertTrue(objects.isEmpty());
    }

    @Test
    public void testParseGameObjects_basicObject() throws Exception {
        String json = "{\n" +
                "  \"objets\": [\n" +
                "      {\n" +
                "        \"id\": \"baie_revigorante\",\n" +
                "        \"nom\": \"Baie Revigorante\",\n" +
                "        \"description\": \"Restaure 20 PV au Bugémon actif.\",\n" +
                "        \"categorie\": \"soin\",\n" +
                "        \"effet\": {\n" +
                "          \"type\": \"soin\",\n" +
                "          \"cible\": \"lanceur\",\n" +
                "          \"valeur\": 20\n" +
                "        },\n" +
                "        \"sprite\": \"baie_revigorante.png\"\n" +
                "      }\n" +
                "  ]\n" +
                "}";

        File file = createTempJson(json);
        Map<String, GameObject> objects = gameObjectRepository.findAll(file.toURI().toURL());

        assertEquals(1, objects.size());
        assertTrue(objects.containsKey("baie_revigorante"));

        GameObject obj = objects.get("baie_revigorante");

        assertEquals("Baie Revigorante", obj.getName());
        assertEquals(EffectType.HEAL, obj.getEffect().getType());
    }

    @Test
    public void testParseGameObjects_statModifier() throws Exception {
        String json = "{\n" +
                "  \"objets\": [\n" +
                "    {\n" +
                "      \"id\": \"serum_offensif\",\n" +
                "      \"nom\": \"Sérum Offensif\",\n" +
                "      \"description\": \"Augmente l'attaque du Bugémon actif de 10.\",\n" +
                "      \"categorie\": \"boost\",\n" +
                "      \"effet\": {\n" +
                "        \"type\": \"stat_modifier\",\n" +
                "        \"cible\": \"lanceur\",\n" +
                "        \"stat\": \"attaque\",\n" +
                "        \"modificateur\": 10,\n" +
                "        \"duree\": \"permanent\"\n" +
                "      },\n" +
                "      \"sprite\": \"serum_offensif.png\"\n" +
                "    }\n" +
                "  ]\n" +
                "}";

        File file = createTempJson(json);
        Map<String, GameObject> objects = gameObjectRepository.findAll(file.toURI().toURL());

        GameObject obj = objects.get("serum_offensif");

        assertEquals(EffectType.STAT_MODIFIER, obj.getEffect().getType());
        assertEquals(Stat.ATTACK, obj.getEffect().getStat());
        assertEquals(10, obj.getEffect().getModifier());
    }

    @Test
    public void testParseGameObjects_multipleObjects() throws Exception {
        String json = "{\n" +
                "  \"objets\": [\n" +
                "    {\n" +
                "      \"id\": \"potion\",\n" +
                "      \"nom\": \"Potion\",\n" +
                "      \"description\": \"Soigne\",\n" +
                "      \"categorie\": \"consommable\",\n" +
                "      \"sprite\": \"potion.png\",\n" +
                "      \"effet\": {\n" +
                "        \"type\": \"soin\",\n" +
                "        \"cible\": \"lanceur\",\n" +
                "        \"valeur\": 10\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"id\": \"antidote\",\n" +
                "      \"nom\": \"Antidote\",\n" +
                "      \"description\": \"Reset malus\",\n" +
                "      \"categorie\": \"consommable\",\n" +
                "      \"sprite\": \"antidote.png\",\n" +
                "      \"effet\": {\n" +
                "        \"type\": \"reset_malus\",\n" +
                "        \"cible\": \"lanceur\"\n" +
                "      }\n" +
                "    }\n" +
                "  ]\n" +
                "}";

        File file = createTempJson(json);
        Map<String, GameObject> objects = gameObjectRepository.findAll(file.toURI().toURL());

        assertEquals(2, objects.size());
    }

    // ------------------------
    // Tests parseStartingInventory
    // ------------------------

    @Test
    public void testParseStartingInventory_basic() throws Exception {
        String jsonObjects = "{\n" +
                "  \"objets\": [\n" +
                "    {\n" +
                "      \"id\": \"baume_reparateur\",\n" +
                "      \"nom\": \"Baume Réparateur\",\n" +
                "      \"description\": \"Annule tous les malus.\",\n" +
                "      \"categorie\": \"soin\",\n" +
                "      \"effet\": {\n" +
                "        \"type\": \"reset_malus\",\n" +
                "        \"cible\": \"lanceur\"\n" +
                "      },\n" +
                "      \"sprite\": \"baume_reparateur.png\"\n" +
                "    }\n" +
                "  ]\n" +
                "}";

        File objectsFile = createTempJson(jsonObjects);
        Map<String, GameObject> objects = gameObjectRepository.findAll(objectsFile.toURI().toURL());

        String jsonInventory = "{\n" +
                "  \"inventaire_depart\": {\n" +
                "    \"baume_reparateur\": 3\n" +
                "  }\n" +
                "}";

        File inventoryFile = createTempJson(jsonInventory);
        Map<GameObject, Integer> inventory =
                gameObjectRepository.findStartingInventory(inventoryFile.toURI().toURL(), objects);

        assertEquals(1, inventory.size());

        GameObject potion = objects.get("baume_reparateur");
        // Utilisation de .intValue() pour éviter l'ambiguïté assertEquals(Object, Object) vs assertEquals(long, long)
        assertEquals(3, inventory.get(potion).intValue());
    }

    @Test
    public void testParseStartingInventory_multipleObjects() throws Exception {
        String jsonObjects = "{\n" +
                "  \"objets\": [\n" +
                "    {\n" +
                "      \"id\": \"potion\",\n" +
                "      \"nom\": \"Potion\",\n" +
                "      \"description\": \"Soigne\",\n" +
                "      \"categorie\": \"consommable\",\n" +
                "      \"sprite\": \"potion.png\",\n" +
                "      \"effet\": {\n" +
                "        \"type\": \"soin\",\n" +
                "        \"cible\": \"lanceur\",\n" +
                "        \"valeur\": 10\n" +
                "      }\n" +
                "    }\n" +
                "  ]\n" +
                "}";

        File objectsFile = createTempJson(jsonObjects);
        Map<String, GameObject> objects = gameObjectRepository.findAll(objectsFile.toURI().toURL());

        String jsonInventory = "{\n" +
                "  \"inventaire_depart\": {\n" +
                "    \"potion\": 5\n" +
                "  }\n" +
                "}";

        File inventoryFile = createTempJson(jsonInventory);
        Map<GameObject, Integer> inventory =
                gameObjectRepository.findStartingInventory(inventoryFile.toURI().toURL(), objects);

        assertEquals(5, inventory.values().iterator().next().intValue());
    }

    @Test
    public void testParseStartingInventory_unknownObjectIgnored() throws Exception {
        String jsonObjects = "{\n  \"objets\": []\n}";

        File objectsFile = createTempJson(jsonObjects);
        Map<String, GameObject> objects = gameObjectRepository.findAll(objectsFile.toURI().toURL());

        String jsonInventory = "{\n" +
                "  \"inventaire_depart\": {\n" +
                "    \"objet_inconnu\": 2\n" +
                "  }\n" +
                "}";

        File inventoryFile = createTempJson(jsonInventory);
        Map<GameObject, Integer> inventory =
                gameObjectRepository.findStartingInventory(inventoryFile.toURI().toURL(), objects);

        assertEquals(0, inventory.size());
    }
}