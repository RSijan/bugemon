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
    public AttackService(AttackRepository attackRepository) {
        this.attackRepository = attackRepository;
    }

    public List<Attack> getAllAttacks(URL filePath) {
        return attackRepository.findAll(filePath);
    }

    public Attack getRandomAttack(URL filePath) {
        List<Attack> allAttacks = attackRepository.findAll(filePath);
        Random random = new Random();
        return allAttacks.get(random.nextInt(allAttacks.size()));
    }
}
