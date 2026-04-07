package ulb.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.attack.Attack;
import ulb.repositories.AttackRepository;
import java.net.URL;
import java.util.List;
import java.util.Random;

@Singleton
public class AttackService {

    private final AttackRepository attackRepository;

    @Inject
    public AttackService(final AttackRepository attackRepository) {
        this.attackRepository = attackRepository;
    }

    /**
     * Returns all attacks available in the given JSON resource.
     *
     * @param filePath URL pointing to the attacks JSON file
     * @return list of parsed attacks
     */
    public List<Attack> getAllAttacks(final URL filePath) {
        return attackRepository.findAll(filePath);
    }

    /**
     * Picks a random attack from the given JSON resource.
     *
     * @param filePath URL pointing to the attacks JSON file
     * @return randomly selected attack
     */
    public Attack getRandomAttack(final URL filePath) {
        List<Attack> allAttacks = attackRepository.findAll(filePath);
        Random random = new Random();
        return allAttacks.get(random.nextInt(allAttacks.size()));
    }
}
