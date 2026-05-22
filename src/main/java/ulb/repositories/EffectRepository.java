package ulb.repositories;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.inject.Singleton;
import ulb.config.JsonKeys;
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

        final EffectType effectType = EffectType.fromString(effectNode.get(JsonKeys.TYPE).asText());
        final TargetType targetType = TargetType.fromString(effectNode.get(JsonKeys.TARGET).asText());
        final int value = effectNode.has(JsonKeys.VALUE) ? effectNode.get(JsonKeys.VALUE).asInt() : 0;
        final Stat stat = effectNode.has(JsonKeys.STAT) ? Stat.fromString(effectNode.get(JsonKeys.STAT).asText()) : null;
        final int modifier = effectNode.has(JsonKeys.MODIFIER) ? effectNode.get(JsonKeys.MODIFIER).asInt() : 0;
        final EffectDuration effectDuration = effectNode.has(JsonKeys.DURATION) ? EffectDuration.fromString(effectNode.get(JsonKeys.DURATION).asText()) : null;

        if (targetType == TargetType.TEAM && effectSource == EffectSource.ITEM) {
            throw new IllegalArgumentException("Un objet ne peut pas cibler une équipe");
        }
        return new Effect(effectType, targetType, stat, value, modifier, effectDuration);
    }
}