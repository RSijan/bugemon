package ulb.repositories;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;
import ulb.models.Effect;
import ulb.models.attack.EffectType;
import ulb.models.attack.Stat;
import ulb.models.attack.TargetType;

import static org.junit.Assert.assertEquals;

public class EffectRepositoryTest {

    private final EffectRepository repo = new EffectRepository();

    @Test
    public void testParseHealEffect() {
        JsonNode node = new ObjectMapper().createObjectNode()
                .put("type", "soin")
                .put("cible", "lanceur")
                .put("valeur", 20);

        Effect effect = repo.parseEffect(node);

        assertEquals(EffectType.HEAL, effect.getEffectType());
        assertEquals(TargetType.SELF, effect.getTargetType());
        assertEquals(20, effect.getValue());
    }

    @Test
    public void testParseStatModifier() {
        JsonNode node = new ObjectMapper().createObjectNode()
                .put("type", "stat_modifier")
                .put("cible", "adversaire")
                .put("stat", "attaque")
                .put("modificateur", 5)
                .put("duree", "permanent");

        Effect effect = repo.parseEffect(node);

        assertEquals(EffectType.STAT_MODIFIER, effect.getEffectType());
        assertEquals(TargetType.ENEMY, effect.getTargetType());
        assertEquals(Stat.ATTACK, effect.getStat());
        assertEquals(5, effect.getModifier());
    }

//    @Test(expected = IllegalArgumentException.class) todo mettre en place le effectSource
//    public void testObjectCannotTargetTeam() {
//        JsonNode node = new ObjectMapper().createObjectNode()
//                .put("type", "soin")
//                .put("cible", "equipe");
//
//        repo.parseEffect(node, EffectSource.ITEM); // si tu passes source
//    }
}