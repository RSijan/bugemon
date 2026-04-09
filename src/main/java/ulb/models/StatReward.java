package ulb.models;

import javafx.scene.image.Image;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.checker.units.qual.C;
import ulb.config.Config;
import ulb.models.attack.Stat;
import ulb.models.bugemon.Bugemon;
import ulb.utils.Log;

import java.io.IOException;
import java.util.Objects;
import java.util.Random;
import static ulb.config.Config.BUGZILLA_SPRITE_PATH;

/**
 * Model representing a permanent attribute enhancement for a specific Bugémon.
 * <p>
 * This class extends {@link TargetedReward} and encapsulates the logic for
 * boosting a Bugémon's base statistics, such as Health Points, Attack, Defense,
 * or Initiative. It handles the mapping between the internal {@code Statistic}
 * enum and the core {@link Bugemon} stat modification methods, while also
 * providing functionality to generate randomized stat bonuses based on
 * global configuration limits.
 * </p>
 */
public class StatReward extends TargetedReward {
    Log LOG = new Log(StatReward.class);
    Statistic stat;
    int modifier;

    /**
     * Constructs a StatReward with a specific statistic and its increment value.
     *
     * @param stat     the statistic type to be increased.
     * @param modifier the amount by which the statistic will be increased.
     */
    public StatReward(final Statistic stat, final int modifier) {
        this.stat = stat;
        this.modifier = modifier;
    }

    /**
     * Applies the statistic bonus to the given Bugemon.
     *
     * @param bugemon the Bugemon receiving the statistic upgrade.
     */
    @Override
    public void apply(final Bugemon bugemon) {
        switch(stat) {
            case HP ->
                bugemon.increaseMaxHP(modifier);
            case ATTACK ->
                bugemon.updateStat(Stat.ATTACK, modifier);
            case DEFENSE ->
                bugemon.updateStat(Stat.DEFENSE, modifier);
            case INITIATIVE ->
                bugemon.updateStat(Stat.INITIATIVE, modifier);
        }
    }

    /**
     * Generates a random StatReward with a random statistic and a random modifier
     * within the configured limits.
     *
     * @return a new randomized StatReward instance.
     */
    public Reward getRandom() {
        Random random = new Random();
        final Statistic statistic = Statistic.values()[random.nextInt(0, Statistic.values().length)];
        final int modifier = random.nextInt(1, Config.MAX_STAT_UPGRADE);
        return new StatReward(statistic, modifier);
    }

    /**
     * Returns the type of statistic that this reward modifies.
     *
     * @return the {@code Statistic} enum value.
     */
    public Statistic getStat() {
        return stat;
    }

    /**
     * Returns the value of the modifier applied by this reward.
     *
     * @return the integer bonus value.
     */
    public int getModifier() {
        return modifier;
    }

    /**
     * Gets the display name of the stat reward.
     *
     * @return a formatted string showing the bonus amount and the stat name.
     */
    @Override
    public String getName() {
        return "Bonus de stat : +" + modifier + " " + stat.toString();
    }

    /**
     * Gets a detailed description of the reward's effect.
     *
     * @return a string describing which stat is increased and by how much.
     */
    @Override
    public String getDesc() {
        return "Augmente la stat " + stat.toString() + " d'un Bugemon choisi de " + modifier + " points.";
    }

    /**
     * Retrieves the visual representation of the reward.
     *
     * @return an {@code Image} object, or {@code null} if the resource cannot be loaded.
     */
    @Override
    public @Nullable Image getImage() {
        try {
            return new Image(Objects.requireNonNull(getClass().getResource(BUGZILLA_SPRITE_PATH)).openStream()); // Placeholder given we do not have actual images for moves
        } catch (IOException e) {
            LOG.warn("Impossible de charger l'image: " + e);
            return null;
        }
    }

    public enum Statistic {

        HP, ATTACK, DEFENSE, INITIATIVE
    }
}
