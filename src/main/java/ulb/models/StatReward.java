package ulb.models;

import javafx.scene.image.Image;
import ulb.config.Config;
import ulb.controllers.IMetaController;
import ulb.controllers.MetaController;
import ulb.controllers.reward.BugemonRewardScreenController;
import ulb.models.attack.Stat;
import ulb.models.bugemon.Bugemon;

import java.io.IOException;
import java.util.Objects;
import java.util.Random;

import static ulb.config.Config.BUGZILLA_SPRITE_PATH;

public class StatReward extends TargetedReward {
    public enum Statistic {
        HP,
        ATTACK,
        DEFENSE,
        INITIATIVE
    }

    Statistic stat;
    int modifier;

    public StatReward(IMetaController metaController, BugemonRewardScreenController bugemonRewardScreenController, Statistic stat, int modifier) {
        super(metaController, bugemonRewardScreenController);
        this.stat = stat;
        this.modifier = modifier;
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
    public Image getImage() {
        try {
            return new Image(Objects.requireNonNull(getClass().getResource(BUGZILLA_SPRITE_PATH)).openStream()); // Placeholder given we do not have actual images for moves
        } catch (IOException e) {
            e.printStackTrace();
            return null; // swagever
        }
    }

    public static Reward getRandom(IMetaController metaController, BugemonRewardScreenController bugemonRewardScreenController) {
        Random random = new Random();
        Statistic statistic = Statistic.values()[random.nextInt(0, Statistic.values().length)];
        int modifier = random.nextInt(0, Config.MAX_STAT_UPGRADE);
        return new StatReward(metaController, bugemonRewardScreenController, statistic, modifier);
    }
}
