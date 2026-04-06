package ulb.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.exceptions.BugemonNameUsedException;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.repositories.BugemonRepository;

import java.io.IOException;
import java.util.List;

@Singleton
public class BugemonService {
    private final BugemonRepository bugemonRepository;

    @Inject
    public BugemonService(BugemonRepository bugemonRepository) {
        this.bugemonRepository = bugemonRepository;
    }

    /**
     * Retrieves the full bugedex loaded from persistence.
     *
     * @return list of all available bugemons
     */
    public List<Bugemon> getBugedex() {
        return bugemonRepository.findAll();
    }

    /**
     * Checks whether a bugemon already exists by name.
     *
     * <p>The match is case-insensitive and ignores leading/trailing spaces.</p>
     *
     * @param name candidate bugemon name
     * @return true if a bugemon with that name already exists, false otherwise
     */
    public boolean existsByName(String name) {
        return bugemonRepository.existsByName(name);
    }

    /**
     * Persists a new bugemon to the underlying repository.
     *
     * @param name       bugemon name
     * @param type       bugemon elemental type
     * @param hp         health points
     * @param attack     attack stat value
     * @param defence    defense stat value
     * @param initiative initiative stat value
     * @param attacks    selected attacks
     * @param sprite     sprite resource path
     * @param isStarter  starter flag
     * @throws Exception when persistence fails or if a bugemon with same name already exists
     */
    public void saveBugemon(String name, Type type, int hp, int attack,
                            int defence, int initiative,
                            List<Attack> attacks, String sprite, boolean isStarter) throws IOException, BugemonNameUsedException {
        bugemonRepository.save(name, type, hp, attack, defence, initiative, attacks, sprite, isStarter);
    }
}
