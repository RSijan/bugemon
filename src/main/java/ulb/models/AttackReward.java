package ulb.models;

import javafx.scene.image.Image;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.repositories.AttackRepository;
import ulb.services.AttackService;
import ulb.utils.Log;
import java.io.IOException;
import java.util.Objects;
import ulb.config.Config;

public class AttackReward extends TargetedReward {
    private static final Log LOG = new Log(AttackReward.class);
    private final AttackService attackService = new AttackService(new AttackRepository());

    private final Attack attack;
    private int indexToReplace = -1;
    public AttackReward(Attack attack) {
        this.attack = attack;
    }

    @Override
    public void apply(Bugemon bugemon) {
        if (indexToReplace != -1) {
            bugemon.replaceAttack(indexToReplace, attack);
        } else {
            LOG.warn("Index to replace not set in AttackReward");
        }
    }

    @Override
    public String getName() {
        return "Nouvelle attaque: " + attack.getName();
    }

    @Override
    public String getDesc() {
        return "Apprend '" + attack.getName() + "' a un Bugemon de votre choix. C'est une attaque type "
                + attack.getType() + " de puissance " + attack.getPower();
    }

    @Override
    public Image getImage() {
        try {
            // Placeholder given we do not have actual images for moves
            return new Image(Objects.requireNonNull(getClass().getResource(Config.BOULDAX_SPRITE_PATH)).openStream());
        } catch (IOException e) {
            LOG.error("Unable to load reward image", e);
            // swagever
            return null;
        }
    }

    public Reward getRandom() {
        Attack randomAttack = this.attackService.getRandomAttack(
                Objects.requireNonNull(AttackReward.class.getResource(Config.ATTACKS_JSON_PATH)));
        return new AttackReward(randomAttack);
    }

    public void setIndexToReplace(int index) {
        this.indexToReplace = index;
    }

    public Attack getAttack() {
        return attack;
    }
}
