package ulb.models.combat;

import ulb.models.combat.actions.AttackAction;
import ulb.models.combat.actions.CombatAction;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.combat.actions.CombatContext;
import ulb.models.team.Team;
import ulb.services.skilltree.PassiveSkillService;

import java.util.List;
import java.util.Random;

/**
 * Controller responsible for the decision-making of the computer-controlled opponent.
 * Analyzes the current state of the combat and generates a {@link CombatAction}
 * (such as attacking or switching Bugemons) to be executed during the turn.
 */
public class EnemyAI {
    private final Random random;

    public EnemyAI(Random random) {
        this.random = random;
    }

    /**
     * Determines the next combat action for the enemy based on the current combat state.
     * @param enemyTeam The AI's team.
     * @param playerTeam The opponent's team.
     * @param skillService Service handling passive skills.
     * @param logger The combat logger.
     * @param effectProcessor The processor for combat effects.
     * @return A valid CombatAction to be executed this turn.
     */
    public CombatAction decideAction(Team enemyTeam, Team playerTeam, PassiveSkillService skillService,
                                     CombatLogger logger, EffectProcessor effectProcessor) {
        Bugemon attacker = enemyTeam.getActiveBugemon();
        Bugemon defender = playerTeam.getActiveBugemon();

        Attack attack = pickRandomAttack(attacker);
        CombatContext combatContext = new CombatContext(skillService, logger, effectProcessor);
        return new AttackAction(
                attacker, defender, attack, false, combatContext, enemyTeam
        );
    }

    /**
     * Selects a random attack from the given Bugemon's available moveset.
     * @param attacker The Bugemon performing the attack.
     * @return A randomly chosen Attack.
     * @throws IllegalStateException If the attacker is null or has no available attacks.
     */
    private Attack pickRandomAttack(Bugemon attacker) {
        if (attacker == null) {
            throw new IllegalStateException("L'attaquant est null");
        }
        List<Attack> moveSet = attacker.getMoveSet();
        if (moveSet == null || moveSet.isEmpty()) {
            throw new IllegalStateException("L'attaquant n'a pas de capacités.");
        }
        return moveSet.get(random.nextInt(moveSet.size()));
    }
}