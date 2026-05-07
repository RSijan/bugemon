package ulb.services.network;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.network.messages.challenges.SendCustomsBugemonsMessage;
import ulb.network.messages.dto.BugemonDTO;
import ulb.repositories.BugemonRepository;

import java.util.List;

/**
 * Service responsible for building network messages containing
 * the local player's custom Bugemons.
 */
@Singleton
public class CustomBugemonMessageBuilder {

    private final BugemonRepository repository;

    @Inject
    public CustomBugemonMessageBuilder(BugemonRepository repository) {
        this.repository = repository;
    }

    /**
     * Builds a network message containing all locally created custom Bugemons
     * serialized as DTOs and targeted to the specified opponent.
     *
     * @param opponentId the ID of the opponent player
     * @return the message ready to be sent through the network layer
     */
    public SendCustomsBugemonsMessage build(String opponentId) {

        List<Bugemon> customs =
                repository.findCustomBugemons();

        List<BugemonDTO> dtos = customs.stream()
                .map(this::toDTO)
                .toList();

        return new SendCustomsBugemonsMessage(
                dtos,
                opponentId
        );
    }

    /**
     * Converts a Bugemon into its transferable DTO representation.
     *
     * @param bugemon the Bugemon to serialize
     * @return the corresponding DTO
     */
    private BugemonDTO toDTO(Bugemon bugemon) {

        return new BugemonDTO(
                bugemon.getBaseData(),
                bugemon.getMoveSet()
                        .stream()
                        .map(Attack::getId)
                        .toList(),
                bugemon.getCurrentHP(),
                bugemon.getLevel()
        );
    }
}
