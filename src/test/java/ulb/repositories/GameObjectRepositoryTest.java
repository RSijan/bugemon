package ulb.repositories;

import org.junit.Test;
import ulb.models.gameobject.GameObject;
import ulb.models.effect.EffectType;

import java.io.File;
import java.io.FileWriter;
import java.util.Map;

import org.junit.Assert;

import static org.junit.Assert.assertNotNull;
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

    @Test
    public void testInvalidJsonReturnsEmptyMap() throws Exception {
        File file = createTempJson("invalid json");

        Map<String, GameObject> objects =
                gameObjectRepository.findAll(file.toURI().toURL());

        assertTrue(objects.isEmpty());
    }

    @Test
    public void testParseGameObjectsBasicObject() throws Exception {
        String json = """
                {
                  "objets": [
                      {
                        "id": "baie_revigorante",
                        "nom": "Baie Revigorante",
                        "description": "Restaure 20 PV au Bugémon actif.",
                        "categorie": "soin",
                        "effet": {
                          "type": "soin",
                          "cible": "lanceur",
                          "valeur": 20
                        },
                        "sprite": "baie_revigorante.png"
                      }
                  ]
                }""";

        File file = createTempJson(json);
        Map<String, GameObject> objects = gameObjectRepository.findAll(file.toURI().toURL());

        Assert.assertEquals(1, objects.size());
        assertTrue(objects.containsKey("baie_revigorante"));

        GameObject obj = objects.get("baie_revigorante");

        Assert.assertEquals("Baie Revigorante", obj.getName());
        Assert.assertEquals(EffectType.HEAL, obj.getEffect().getEffectType());
    }

    @Test
    public void testParseGameObjectsStatModifier() throws Exception {
        String json = """
                {
                  "objets": [
                    {
                      "id": "serum_offensif",
                      "nom": "Sérum Offensif",
                      "description": "Augmente l'attaque du Bugémon actif de 10.",
                      "categorie": "boost",
                      "effet": {
                        "type": "stat_modifier",
                        "cible": "lanceur",
                        "stat": "attaque",
                        "modificateur": 10,
                        "duree": "permanent"
                      },
                      "sprite": "serum_offensif.png"
                    }
                  ]
                }""";

        File file = createTempJson(json);
        Map<String, GameObject> objects = gameObjectRepository.findAll(file.toURI().toURL());

        GameObject obj = objects.get("serum_offensif");
        assertNotNull(obj.getEffect());
        Assert.assertEquals(EffectType.STAT_MODIFIER, obj.getEffect().getEffectType());
    }

    @Test
    public void testParseGameObjectsMultipleObjects() throws Exception {
        String json = """
                {
                  "objets": [
                    {
                      "id": "potion",
                      "nom": "Potion",
                      "description": "Soigne",
                      "categorie": "consommable",
                      "sprite": "potion.png",
                      "effet": {
                        "type": "soin",
                        "cible": "lanceur",
                        "valeur": 10
                      }
                    },
                    {
                      "id": "antidote",
                      "nom": "Antidote",
                      "description": "Reset malus",
                      "categorie": "consommable",
                      "sprite": "antidote.png",
                      "effet": {
                        "type": "reset_malus",
                        "cible": "lanceur"
                      }
                    }
                  ]
                }""";

        File file = createTempJson(json);
        Map<String, GameObject> objects = gameObjectRepository.findAll(file.toURI().toURL());

       Assert.assertEquals(2, objects.size());
    }

    @Test
    public void testParseStartingInventoryBasic() throws Exception {
        String jsonObjects = """
                {
                  "objets": [
                    {
                      "id": "baume_reparateur",
                      "nom": "Baume Réparateur",
                      "description": "Annule tous les malus.",
                      "categorie": "soin",
                      "effet": {
                        "type": "reset_malus",
                        "cible": "lanceur"
                      },
                      "sprite": "baume_reparateur.png"
                    }
                  ]
                }""";

        File objectsFile = createTempJson(jsonObjects);
        Map<String, GameObject> objects = gameObjectRepository.findAll(objectsFile.toURI().toURL());

        String jsonInventory = """
                {
                  "inventaire_depart": {
                    "baume_reparateur": 3
                  }
                }""";

        File inventoryFile = createTempJson(jsonInventory);
        Map<GameObject, Integer> inventory =
                gameObjectRepository.findStartingInventory(inventoryFile.toURI().toURL(), objects);

        Assert.assertEquals(1, inventory.size());

        GameObject potion = objects.get("baume_reparateur");
        // Utilisation de .intValue() pour éviter l'ambiguïté assertEquals(Object, Object) vs assertEquals(long, long)
        Assert.assertEquals(3, inventory.get(potion).intValue());
    }

    @Test
    public void testParseStartingInventoryMultipleObjects() throws Exception {
        String jsonObjects = """
                {
                  "objets": [
                    {
                      "id": "potion",
                      "nom": "Potion",
                      "description": "Soigne",
                      "categorie": "consommable",
                      "sprite": "potion.png",
                      "effet": {
                        "type": "soin",
                        "cible": "lanceur",
                        "valeur": 10
                      }
                    }
                  ]
                }""";

        File objectsFile = createTempJson(jsonObjects);
        Map<String, GameObject> objects = gameObjectRepository.findAll(objectsFile.toURI().toURL());

        String jsonInventory = """
                {
                  "inventaire_depart": {
                    "potion": 5
                  }
                }""";

        File inventoryFile = createTempJson(jsonInventory);
        Map<GameObject, Integer> inventory =
                gameObjectRepository.findStartingInventory(inventoryFile.toURI().toURL(), objects);

        Assert.assertEquals(5, inventory.values().iterator().next().intValue());
    }

    @Test
    public void testParseStartingInventoryUnknownObjectIgnored() throws Exception {
        String jsonObjects = """
                {
                  "objets": []
                }""";

        File objectsFile = createTempJson(jsonObjects);
        Map<String, GameObject> objects = gameObjectRepository.findAll(objectsFile.toURI().toURL());

        String jsonInventory = """
                {
                  "inventaire_depart": {
                    "objet_inconnu": 2
                  }
                }""";

        File inventoryFile = createTempJson(jsonInventory);
        Map<GameObject, Integer> inventory =
                gameObjectRepository.findStartingInventory(inventoryFile.toURI().toURL(), objects);

        Assert.assertEquals(0, inventory.size());
    }
}