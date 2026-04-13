package ulb.repositories;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.inject.Singleton;
import ulb.models.Effect;
import ulb.models.EffectDuration;
import ulb.models.attack.EffectType;
import ulb.models.attack.Stat;
import ulb.models.attack.TargetType;

@Singleton
public class EffectRepository {

    /**
     * Parses the effect-specific details from a JSON node into a {@link Effect}.
     *
     * @param effectNode the JSON node containing effect parameters like value, stat, and duration
     * @return a populated {@code Effect} instance
     */
    public Effect parseEffect(JsonNode effectNode) {
        if (effectNode == null) return null;

        final EffectType effectType = EffectType.fromString(effectNode.get("type").asText());
        final TargetType targetType = TargetType.fromString(effectNode.get("cible").asText());
        final int value = effectNode.has("valeur") ? effectNode.get("valeur").asInt() : 0;
        final Stat stat = effectNode.has("stat") ? Stat.fromString(effectNode.get("stat").asText()) : null;
        final int modifier = effectNode.has("modificateur") ? effectNode.get("modificateur").asInt() : 0;
        final EffectDuration effectDuration = effectNode.has("duree") ? EffectDuration.fromString(effectNode.get("duree").asText()) : null;

        return new Effect(effectType, targetType, stat, value, modifier, effectDuration);
    }
}