package ulb.models.combat_actions;

import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.combat.CombatLogger;
import ulb.models.combat.EffectProcessor;
import ulb.models.damage.DamageCalculator;
import ulb.models.effect.Effect;
import ulb.models.team.Team;
import ulb.services.PassiveSkillService;
import ulb.utils.Log;

/**
 * Encapsulates the complete logic of a combat attack.
 * Handles damage calculation (including type modifiers and critical hits),
 * applying damage to the defender, and triggering the effects associated with the attack.
 */
public class AttackAction implements CombatAction {
    private static final Log LOG = new Log(AttackAction.class);

    private final Bugemon attacker;
    private final Bugemon defender;
    private final Attack attack;
    private final boolean isAttackerPlayer;
    private final PassiveSkillService passiveSkillService;
    private final CombatLogger logger;
    private final EffectProcessor effectProcessor;
    private final Team attackerTeam;

    public AttackAction(Bugemon attacker, Bugemon defender, Attack attack, boolean isAttackerPlayer,
                        PassiveSkillService passiveSkillService, CombatLogger logger,
                        EffectProcessor effectProcessor, Team attackerTeam) {
        this.attacker = attacker;
        this.defender = defender;
        this.attack = attack;
        this.isAttackerPlayer = isAttackerPlayer;
        this.passiveSkillService = passiveSkillService;
        this.logger = logger;
        this.effectProcessor = effectProcessor;
        this.attackerTeam = attackerTeam;
    }

    /**
     * Executes the attack, calculating and applying damage and potential effects to the defender.
     */
    @Override
    public void process() {
        float typeMultiplier = 1.0f;
        int critBonus = 0;

        if (isAttackerPlayer && passiveSkillService != null) {
            typeMultiplier = (float) passiveSkillService.getTypeDamageMultiplier(attack.getType());
            critBonus = passiveSkillService.getCriticalHitChanceBonus();
            LOG.log("Multiplier: " + typeMultiplier + ", Crit bonus: " + critBonus);
        }

        DamageCalculator damageCalculator = new DamageCalculator(attacker, defender, attack, typeMultiplier, critBonus);
        int damage = (int) damageCalculator.calculateDamage();
        defender.takeDamage(damage);

        logger.logAttack(attacker, defender, attack, damage);

        Effect effect = attack.getEffect();
        if (effect != null) {
            effectProcessor.applyAttackEffect(effect, attacker, defender, attackerTeam);
            logger.logEffect(attacker, defender, effect);
        }

        logger.logEffectiveness(damageCalculator.getMultiplier(), attacker, defender);
    }
}