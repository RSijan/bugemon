package ulb.models;

import javafx.scene.image.Image;
import org.checkerframework.checker.nullness.qual.Nullable;
import ulb.config.Config;
import ulb.models.attack.Stat;
import ulb.models.bugemon.Bugemon;
import ulb.utils.Log;

import java.io.IOException;
import java.util.Objects;
import java.util.Random;

import static ulb.config.Config.BUGZILLA_SPRITE_PATH;

public class StatReward extends TargetedReward {
    Statistic stat;
    int modifier;

    public StatReward(Statistic stat, int modifier) {
        this.stat = stat;
        this.modifier = modifier;
    }

    public static Reward getRandom() {
        Random random = new Random();
        Statistic statistic = Statistic.values()[random.nextInt(0, Statistic.values().length)];
        int modifier = random.nextInt(0, Config.MAX_STAT_UPGRADE);
        return new StatReward(statistic, modifier);
    }

    public Statistic getStat() {
        return stat;
    }

    public int getModifier() {
        return modifier;
    }

    @Override
    public void apply(Bugemon bugemon) {
        switch (stat) {
            case HP -> bugemon.increaseMaxHP(modifier);
            case ATTACK -> bugemon.updateStat(Stat.ATTACK, modifier);
            case DEFENSE -> bugemon.updateStat(Stat.DEFENSE, modifier);
            case INITIATIVE -> bugemon.updateStat(Stat.INITIATIVE, modifier);
        }
    }

    @Override
    public String getName() {
        return "Bonus de stat : +" + modifier + " " + stat.toString();
    }

    @Override
    public String getDesc() {
        return "Augmente la stat " + stat.toString() + " d'un Bugemon choisi de " + modifier + " points.";
    }

    @Override
    public @Nullable Image getImage() {
        try {
            return new Image(Objects.requireNonNull(getClass().getResource(BUGZILLA_SPRITE_PATH)).openStream()); // Placeholder given we do not have actual images for moves
        } catch (IOException e) {
            Log.warn("Impossible de charger l'image: " + e);
            return null;
        }
    }

    public enum Statistic {
        HP,
        ATTACK,
        DEFENSE,
        INITIATIVE
    }
}
