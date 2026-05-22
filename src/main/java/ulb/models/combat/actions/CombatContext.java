package ulb.models.combat.actions;

import ulb.models.combat.CombatLogger;
import ulb.models.combat.EffectProcessor;
import ulb.services.skilltree.PassiveSkillService;

public record CombatContext(
        PassiveSkillService passiveSkillService,
        CombatLogger logger,
        EffectProcessor effectProcessor
) {
}
