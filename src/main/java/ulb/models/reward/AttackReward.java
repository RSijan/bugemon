package ulb.models.reward;

import javafx.scene.image.Image;
import org.checkerframework.checker.nullness.qual.Nullable;
import ulb.config.Config;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.repositories.AttackRepository;
import ulb.repositories.BugemonRepository;
import ulb.repositories.PlayerBugedexRepository;
import ulb.services.AttackService;
import ulb.services.bugedex.BugedexService;
import ulb.services.bugemon.BugemonService;
import ulb.services.bugedex.PlayerBugedexService;
import ulb.utils.Log;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import static ulb.config.Config.BOULDAX_SPRITE_PATH;

/**
 * Model representing a reward that grants a new move to a specific Bugémon.
 * <p>
 * This class extends {@link TargetedReward} and encapsulates the logic for
 * modifying a Bugémon's moveset. It stores a specific {@link Attack} and
 * requires an index to be set (usually via a UI controller) before application
 * to determine which existing move should be overwritten.
 * </p>
 * <p>
 * Random attack rewards are generated only from attacks currently unlocked in
 * the player's Bugedex. This ensures the bonus screen never proposes an attack
 * that has not been discovered/unlocked through gameplay progression.
 * </p>
 */
public class AttackReward extends TargetedReward {
    private static final Log LOG = new Log(AttackReward.class);
    private static final Random RANDOM = new Random();
    private final BugedexService bugedexService = new BugedexService(
            new BugemonService(new BugemonRepository(new AttackRepository())),
            new PlayerBugedexService(new PlayerBugedexRepository()),
            new AttackService(new AttackRepository())
    );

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

    @Override
    public void accept(TargetedRewardVisitor visitor) {
        visitor.visit(this);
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
        * Generates a random {@code AttackReward} from the player's unlocked attacks only.
     *
        * <p>The unlocked set is resolved through {@link BugedexService} using the
        * attacks resource file configured by {@link Config#ATTACKS_JSON_PATH}.</p>
        *
        * @return a new {@code AttackReward} containing one randomly selected unlocked attack.
        * @throws IllegalStateException if no unlocked attack is available.
     */
    public Reward getRandom() {
        final URL attacksUrl = Objects.requireNonNull(AttackReward.class.getResource(Config.ATTACKS_JSON_PATH));
        final List<Attack> unlockedAttacks = bugedexService.getUnlockedAttack(attacksUrl);

        if (unlockedAttacks.isEmpty()) {
            throw new IllegalStateException("No unlocked attacks available for AttackReward generation.");
        }

        final int randomIndex = RANDOM.nextInt(unlockedAttacks.size());
        final Attack randomAttack = unlockedAttacks.get(randomIndex);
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
