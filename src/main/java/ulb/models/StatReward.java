package ulb.models;

import javafx.scene.image.Image;
import ulb.config.Config;

import java.io.IOException;
import java.util.Objects;
import java.util.Random;

public class StatReward extends TargetedReward {
    public enum Statistic {
        HP,
        ATTACK,
        DEFENSE,
        INITIATIVE
    }

    Statistic stat;
    int modifier;

    public StatReward(Statistic stat, int modifier) {
        this.stat = stat;
        this.modifier = modifier;
    }

    @Override
    protected void apply(Bugemon bugemon) {
        // TODO: Apply statistic
    }

    @Override
    public String getName() {
        return "+" + modifier + " " + stat.toString();
    }

    @Override
    public String getDesc() {
        return "Augmente la stat " + stat.toString() + " d'un Bugemon choisi de " + modifier + " points.";
    }

    @Override
    public Image getImage() {
        try {
            return new Image(Objects.requireNonNull(getClass().getResource("/ulb/assets/png/bugzilla.png")).openStream()); // Placeholder given we do not have actual images for moves
        } catch (IOException e) {
            e.printStackTrace();
            return null; // swagever
        }
    }

    public static Reward getRandom() {
        Random random = new Random();
        Statistic statistic = Statistic.values()[random.nextInt(0, Statistic.values().length)];
        int modifier = random.nextInt(0, Config.MAX_STAT_UPGRADE);
        return new StatReward(statistic, modifier);
    }
}
