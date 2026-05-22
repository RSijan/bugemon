package ulb.services.combat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;
import ulb.services.skilltree.PassiveSkillService;
import ulb.utils.Log;

/**
 * Service responsible for post-combat outcome effects.
 */
@Singleton
public class CombatOutcomeService {
    private static final Log LOG = new Log(CombatOutcomeService.class);
    private final PassiveSkillService passiveSkillService;

    @Inject
    public CombatOutcomeService(PassiveSkillService passiveSkillService) {
        this.passiveSkillService = passiveSkillService;
    }

    /**
     * Applies post-combat regeneration to alive bugemon if the passive bonus is enabled.
     *
     * @param playerTeam player's team to heal
     */
    public void applyPostCombatRegenIfEnabled(Team playerTeam) {
        int regenPercent = passiveSkillService.getPostCombatRegenPercentage();
        if (regenPercent <= 0) {
            return;
        }

        for (Bugemon bugemon : playerTeam.getMembers()) {
            if (!bugemon.isAlive()) {
                continue;
            }
            int healAmount = (bugemon.getMaxHP() * regenPercent) / 100;
            bugemon.heal(healAmount);
            LOG.log(bugemon.getName() + " has healed " + healAmount + " due to skill tree bonuses.");
        }
    }
}

