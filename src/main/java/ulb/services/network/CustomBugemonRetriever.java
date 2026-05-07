package ulb.services.network;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.exceptions.MoveSetFullException;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.network.messages.challenges.SendCustomsBugemonsMessage;
import ulb.network.messages.dto.BugemonDTO;
import ulb.repositories.AttackRepository;
import ulb.utils.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Service responsible for reconstructing custom Bugemons received
 * through the network from their DTO representations.
 */
@Singleton
public class CustomBugemonRetriever {
    private static final Log LOG =
            new Log(CustomBugemonRetriever.class);

    private final AttackRepository attackRepository;

    @Inject
    public CustomBugemonRetriever(
            AttackRepository attackRepository
    ) {
        this.attackRepository = attackRepository;
    }

    /**
     * Reconstructs all custom Bugemons contained in the received network message.
     *
     * @param msg the received custom Bugemons message
     * @return the reconstructed list of Bugemons
     */
    public List<Bugemon> retrieveFromMessage(
            SendCustomsBugemonsMessage msg
    ) {

        List<Bugemon> reconstructed =
                new ArrayList<>();

        for (BugemonDTO dto :
                msg.getCustomsBugemonsDTOs()) {

            reconstructed.add(
                    reconstructBugemon(dto)
            );
        }

        return reconstructed;
    }

    /**
     * Reconstructs a Bugemon instance from its DTO representation.
     *
     * @param dto the DTO to reconstruct
     * @return the reconstructed Bugemon
     */
    private Bugemon reconstructBugemon(
            BugemonDTO dto
    ) {

        Bugemon bugemon =
                new Bugemon(dto.getBaseData());

        restoreAttacks(
                bugemon,
                dto.getAttackIds()
        );

        bugemon.restoreLevel(
                dto.getLevel()
        );

        return bugemon;
    }

    /**
     * Restores the Bugemon's moveset using attack IDs received from the network.
     *
     * @param bugemon   the Bugemon to update
     * @param attackIds the list of attack IDs to restore
     */
    private void restoreAttacks(
            Bugemon bugemon,
            List<String> attackIds
    ) {

        for (String attackId : attackIds) {

            Attack attack =
                    attackRepository.findById(attackId);

            if (attack == null) {
                LOG.warn(
                        "Unknown attack received: "
                                + attackId
                );
                continue;
            }

            try {
                bugemon.learnAttack(attack);
            } catch (MoveSetFullException e) {
                LOG.warn(
                        "Unable to restore attack: "
                                + attackId
                );
            }
        }
    }
}
