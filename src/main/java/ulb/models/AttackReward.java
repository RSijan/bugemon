package ulb.models;

import javafx.scene.image.Image;
import org.checkerframework.checker.nullness.qual.Nullable;
import ulb.config.Config;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.repositories.AttackRepository;
import ulb.services.AttackService;
import ulb.utils.Log;
import java.io.IOException;
import java.util.Objects;
import static ulb.config.Config.ATTACKS_JSON_PATH;
import static ulb.config.Config.BOULDAX_SPRITE_PATH;

/**
 * Model representing a reward that grants a new move to a specific Bugémon.
 * <p>
 * This class extends {@link TargetedReward} and encapsulates the logic for
 * modifying a Bugémon's moveset. It stores a specific {@link Attack} and
 * requires an index to be set (usually via a UI controller) before application
 * to determine which existing move should be overwritten. It also utilizes
 * {@link AttackService} to facilitate the generation of randomized rewards.
 * </p>
 */
public class AttackReward extends TargetedReward {
    private static final Log LOG = new Log(AttackReward.class);
    private final AttackService attackService = new AttackService(new AttackRepository());

    private final Attack attack;
    private int indexToReplace = -1;

    /**
     * Represents a reward that allows a Bugemon to learn a new attack by replacing an existing one.
     */
    public AttackReward(final Attack attack) {
        this.attack = attack;
    }

    /**
     * Applies the reward to the specified Bugemon by replacing an attack at the pre-set index.
     *
     * @param bugemon The Bugemon receiving the new attack.
     */
    @Override
    public void apply(final Bugemon bugemon) {
        if (indexToReplace != -1) {
            bugemon.replaceAttack(indexToReplace, attack);
        } else {
            LOG.warn("Index to replace not set in AttackReward");
        }
    }

    /**
     * Gets the display name of the reward.
     *
     * @return A string containing the reward type and the attack name.
     */
    @Override
    public String getName() {
        return "Nouvelle attaque: " + attack.getName();
    }

    /**
     * Gets a detailed description of the reward, including the attack's type and power.
     *
     * @return A formatted string describing the attack's effects.
     */
    @Override
    public String getDesc() {
        return "Apprend '" + attack.getName() + "' a un Bugemon de votre choix. C'est une attaque type "
                + attack.getType() + " de puissance " + attack.getPower();
    }

    /**
     * Loads and returns the visual representation of the reward.
     *
     * @return The Image object for the reward, or null if the image fails to load.
     */
    @Override
    public @Nullable Image getImage() {
        try {
            return new Image(Objects.requireNonNull(getClass().getResource(BOULDAX_SPRITE_PATH)).openStream()); // Placeholder given we do not have actual images for moves
        } catch (IOException e) {
            LOG.error("Impossible de charger l'image: ", e);
            return null;
        }
    }

    /**
     * Generates a random AttackReward by fetching a random attack from the data service.
     *
     * @return A new instance of AttackReward with a randomized attack.
     */
    public Reward getRandom() {
        Attack randomAttack = this.attackService.getRandomAttack(
                Objects.requireNonNull(AttackReward.class.getResource(Config.ATTACKS_JSON_PATH)));
        return new AttackReward(randomAttack);
    }


    /**
     * Sets the index of the attack slot to be replaced on the target Bugemon.
     *
     * @param index The index (0-3) of the attack to overwrite.
     */
    public void setIndexToReplace(final int index) {
        this.indexToReplace = index;
    }

    /**
     * Retrieves the attack associated with this reward.
     *
     * @return The attack object.
     */
    public Attack getAttack() {
        return attack;
    }
}
