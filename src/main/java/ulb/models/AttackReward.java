package ulb.models;

import javafx.scene.image.Image;
import org.checkerframework.checker.nullness.qual.Nullable;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.repositories.AttackRepository;
import ulb.services.AttackService;
import ulb.utils.Log;

import java.io.IOException;
import java.util.Objects;

import static ulb.config.Config.ATTACKS_JSON_PATH;
import static ulb.config.Config.BOULDAX_SPRITE_PATH;

public class AttackReward extends TargetedReward {
    private static final AttackService attackService = new AttackService(new AttackRepository());
    Attack attack;
    private int indexToReplace = -1;

    public AttackReward(Attack attack) {
        this.attack = attack;
    }

    public static Reward getRandom() {
        Attack randomAttack = attackService.getRandomAttack(
                Objects.requireNonNull(AttackReward.class.getResource(ATTACKS_JSON_PATH))
        );
        return new AttackReward(randomAttack);
    }

    public void setIndexToReplace(int index) {
        this.indexToReplace = index;
    }

    @Override
    public void apply(Bugemon bugemon) {
        if (indexToReplace != -1) {
            bugemon.replaceAttack(indexToReplace, attack);
        } else {
            Log.warn("Index to replace not set in AttackReward");
        }
    }

    @Override
    public String getName() {
        return "Nouvelle attaque: " + attack.getName();
    }

    @Override
    public String getDesc() {
        return "Apprend '" + attack.getName() + "' a un Bugemon de votre choix. C'est une attaque type " + attack.getType() + " de puissance " + attack.getPower();
    }

    @Override
    public @Nullable Image getImage() {
        try {
            return new Image(Objects.requireNonNull(getClass().getResource(BOULDAX_SPRITE_PATH)).openStream()); // Placeholder given we do not have actual images for moves
        } catch (IOException e) {
            Log.error("Impossible de charger l'image: ", e);
            return null;
        }
    }

    public Attack getAttack() {
        return attack;
    }
}
