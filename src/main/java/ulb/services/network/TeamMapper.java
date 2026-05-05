package ulb.services.network;

import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;
import ulb.network.messages.dto.BugemonDTO;
import ulb.repositories.AttackRepository;
import ulb.exceptions.MoveSetFullException;
import ulb.utils.Log;

import java.util.ArrayList;
import java.util.List;

public class TeamMapper {
    private TeamMapper() {
        /* This utility class should not be instantiated */
    }

    private static final Log LOG = new Log(TeamMapper.class);

    /**
     * Reconstructs a {@link Bugemon} from its DTO representation received over the network.
     * <p>
     * Resolves each attack ID against the local {@link AttackRepository} and applies the
     * Bugemon's dynamic state (current HP) as transmitted by the sender.
     * </p>
     * <p>
     * Note: level restoration is not yet supported as {@link ulb.models.bugemonlevel.BugemonLevel}
     * does not expose a direct setter. The Bugemon will start at level 1 regardless of the DTO value.
     * </p>
     *
     * @param dto        the DTO carrying base data, attack IDs, and dynamic state
     * @param attackRepo the local repository used to resolve attack IDs into {@link Attack} objects
     * @return the reconstructed {@link Bugemon}
     */
    public static Bugemon toBugemon(BugemonDTO dto, AttackRepository attackRepo) {
        Bugemon bugemon = new Bugemon(dto.getBaseData());

        for (String attackId : dto.getAttackIds()) {
            Attack attack = attackRepo.findById(attackId);
            if (attack != null) {
                try {
                    bugemon.learnAttack(attack);
                } catch (MoveSetFullException e) {
                    LOG.error("Erreur: Le DTO contient trop d'attaques pour " + dto.getBaseData().name(), e);
                }
            }
        }

        // Apply current HP: the Bugemon starts at full HP, so we reduce by the missing amount.
        int missingHP = bugemon.getMaxHP() - dto.getCurrentHP();
        if (missingHP > 0) {
            bugemon.takeDamage(missingHP);
        }

        bugemon.restoreLevel(dto.getLevel());

        return bugemon;
    }

    /**
     * Reconstructs a full {@link Team} from a list of {@link BugemonDTO}s received over the network.
     *
     * @param teamName   the name to assign to the reconstructed team
     * @param dtoList    the list of DTOs representing the team members, in order
     * @param attackRepo the local repository used to resolve attack IDs
     * @return the reconstructed {@link Team}
     */
    public static Team toTeam(String teamName, List<BugemonDTO> dtoList, AttackRepository attackRepo) {
        List<Bugemon> bugemons = new ArrayList<>();

        for (BugemonDTO dto : dtoList) {
            bugemons.add(toBugemon(dto, attackRepo));
        }

        return new Team(teamName, bugemons);
    }
}