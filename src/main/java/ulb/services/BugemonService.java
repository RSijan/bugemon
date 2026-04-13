package ulb.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.exceptions.BugemonNameUsedException;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonCreationRequest;
import ulb.models.bugedex.BugemonMasterEntry;
import ulb.repositories.BugemonRepository;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Service class providing the business logic for managing Bugémons and their lifecycle.
 * <p>
 * This class acts as an intermediary between the application controllers and the
 * {@link BugemonRepository}. It exposes methods to retrieve the complete "Bugedex"
 * list, perform validation checks for unique Bugémon names, and handle the
 * registration of new, custom Bugémons into the game's persistence layer.
 * As a {@link Singleton}, it ensures a consistent point of access for Bugémon
 * data throughout the application.
 * </p>
 */
@Singleton
public class BugemonService {

    private final BugemonRepository bugemonRepository;

    /**
     * Constructs a new BugemonService with the required repository.
     * <p>
     * This constructor is annotated with {@code @Inject} to allow the dependency
     * injection framework to provide the necessary {@link BugemonRepository} instance.
     * </p>
     *
     * @param bugemonRepository the repository used for Bugemon data access and persistence
     */
    @Inject
    public BugemonService(final BugemonRepository bugemonRepository) {
        this.bugemonRepository = bugemonRepository;
    }

    /**
     * Checks whether a bugemon already exists by name.
     *
     * <p>The match is case-insensitive and ignores leading/trailing spaces.</p>
     *
     * @param name candidate bugemon name
     * @return true if a bugemon with that name already exists, false otherwise
     */
    public boolean existsByName(final String name) {
        return bugemonRepository.existsByName(name);
    }



    /**
     * Persists a new bugemon to the underlying repository.
     *
     * @param request immutable payload describing the bugemon to create
     * @throws IOException when persistence fails
     * @throws BugemonNameUsedException when a bugemon with same name already exists
     */
    public void saveBugemon(final BugemonCreationRequest request) throws IOException, BugemonNameUsedException {
        bugemonRepository.save(
                request.name(),
                request.type(),
                request.hp(),
                request.attack(),
                request.defense(),
                request.initiative(),
                request.attacks(),
                request.spritePath(),
                request.starter()
        );
    }

    /**
     * Retrieves the full bugedex loaded from persistence.
     *
     * @return list of all available bugemons
     */
    public List<Bugemon> getBugedex() {
        return bugemonRepository.findAll();
    }

    public List<BugemonMasterEntry> getAllMasterEntries() {
        return bugemonRepository.findAllMasterEntries();
    }

    public List<BugemonMasterEntry> getStarterMasterEntries() {
        return bugemonRepository.findStarterMasterEntries();
    }

    public Optional<BugemonMasterEntry> findMasterEntryByName(final String name) {
        return bugemonRepository.findMasterEntryByName(name);
    }
}
