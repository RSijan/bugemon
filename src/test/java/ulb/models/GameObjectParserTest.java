package ulb.models;

import org.junit.jupiter.api.Test;
import ulb.models.*;
import ulb.models.parsers.GameObjectParser;

import java.io.File;
import java.io.FileWriter;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class GameObjectParserTest {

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
    public void testParseGameObjects_basicObject() throws Exception {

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
        }
        """;

        File file = createTempJson(json);

        Map<String, GameObject> objects = GameObjectParser.parseGameObjects(file.getAbsolutePath());

        assertEquals(1, objects.size());
        assertTrue(objects.containsKey("baie_revigorante"));

        GameObject obj = objects.get("baie_revigorante");

        assertEquals("Baie Revigorante", obj.getName());
        assertEquals(EffectType.HEAL, obj.getEffect().getType());
    }

    @Test
    public void testParseGameObjects_statModifier() throws Exception {

        String json = """
        {
          "objets": [
            {
              "id": "serum_offensif",
              "nom": "Sérum Offensif",
              "description": "Augmente l'attaque du Bugémon actif de 10 jusqu'à la fin du combat.",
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
        }
        """;

        File file = createTempJson(json);

        Map<String, GameObject> objects = GameObjectParser.parseGameObjects(file.getAbsolutePath());

        GameObject obj = objects.get("serum_offensif");

        assertEquals(EffectType.STAT_MODIFIER, obj.getEffect().getType());
        assertEquals(Stat.ATTACK, obj.getEffect().getStat());
        assertEquals(10, obj.getEffect().getModifier());
    }

    @Test
    public void testParseGameObjects_multipleObjects() throws Exception {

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
        }
        """;

        File file = createTempJson(json);

        Map<String, GameObject> objects = GameObjectParser.parseGameObjects(file.getAbsolutePath());

        assertEquals(2, objects.size());
    }

    // ------------------------
    // Tests parseStartingInventory
    // ------------------------

    @Test
    public void testParseStartingInventory_basic() throws Exception {

        String jsonObjects = """
        {
          "objets": [
            {
              "id": "baume_reparateur",
              "nom": "Baume Réparateur",
              "description": "Annule tous les malus de statistiques du Bugémon actif.",
              "categorie": "soin",
              "effet": {
                "type": "reset_malus",
                "cible": "lanceur"
              },
              "sprite": "baume_reparateur.png"
            }
          ]
        }
        """;

        File objectsFile = createTempJson(jsonObjects);
        Map<String, GameObject> objects = GameObjectParser.parseGameObjects(objectsFile.getAbsolutePath());

        String jsonInventory = """
        {
          "inventaire_depart": {
            "baume_reparateur": 3
          }
        }
        """;

        File inventoryFile = createTempJson(jsonInventory);

        Map<GameObject, Integer> inventory =
                GameObjectParser.parseStartingInventory(inventoryFile.getAbsolutePath(), objects);

        assertEquals(1, inventory.size());

        GameObject potion = objects.get("baume_reparateur");

        assertEquals(3, inventory.get(potion));
    }

    @Test
    public void testParseStartingInventory_multipleObjects() throws Exception {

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
        }
        """;

        File objectsFile = createTempJson(jsonObjects);
        Map<String, GameObject> objects = GameObjectParser.parseGameObjects(objectsFile.getAbsolutePath());

        String jsonInventory = """
        {
          "inventaire_depart": {
            "potion": 5
          }
        }
        """;

        File inventoryFile = createTempJson(jsonInventory);

        Map<GameObject, Integer> inventory =
                GameObjectParser.parseStartingInventory(inventoryFile.getAbsolutePath(), objects);

        assertEquals(5, inventory.values().iterator().next());
    }

    @Test
    public void testParseStartingInventory_unknownObjectIgnored() throws Exception {

        String jsonObjects = """
        {
          "objets": []
        }
        """;

        File objectsFile = createTempJson(jsonObjects);
        Map<String, GameObject> objects = GameObjectParser.parseGameObjects(objectsFile.getAbsolutePath());

        String jsonInventory = """
        {
          "inventaire_depart": {
            "objet_inconnu": 2
          }
        }
        """;

        File inventoryFile = createTempJson(jsonInventory);

        Map<GameObject, Integer> inventory =
                GameObjectParser.parseStartingInventory(inventoryFile.getAbsolutePath(), objects);

        assertEquals(0, inventory.size());
    }
}
