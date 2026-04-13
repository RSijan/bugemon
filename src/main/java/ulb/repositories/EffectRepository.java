package ulb.repositories;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.inject.Singleton;
import ulb.models.effect.Effect;
import ulb.models.effect.EffectDuration;
import ulb.models.effect.EffectSource;
import ulb.models.effect.EffectType;
import ulb.models.effect.Stat;
import ulb.models.effect.TargetType;

@Singleton
public class EffectRepository {

    /**
     * Parses the effect-specific details from a JSON node into a {@link Effect}.
     *
     * @param effectNode the JSON node containing effect parameters like value, stat, and duration
     * @return a populated {@code Effect} instance
     */
    public Effect parseEffect(JsonNode effectNode, EffectSource effectSource) {
        if (effectNode == null) return null;

        final EffectType effectType = EffectType.fromString(effectNode.get("type").asText());
        final TargetType targetType = TargetType.fromString(effectNode.get("cible").asText());
        final int value = effectNode.has("valeur") ? effectNode.get("valeur").asInt() : 0;
        final Stat stat = effectNode.has("stat") ? Stat.fromString(effectNode.get("stat").asText()) : null;
        final int modifier = effectNode.has("modificateur") ? effectNode.get("modificateur").asInt() : 0;
        final EffectDuration effectDuration = effectNode.has("duree") ? EffectDuration.fromString(effectNode.get("duree").asText()) : null;

        if (targetType == TargetType.TEAM && effectSource == EffectSource.ITEM) {
            throw new IllegalArgumentException("Un objet ne peut pas cibler une équipe");
        }
        return new Effect(effectType, targetType, stat, value, modifier, effectDuration);
    }
}