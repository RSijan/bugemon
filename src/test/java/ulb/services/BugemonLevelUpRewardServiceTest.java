package ulb.services;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Provides;
import org.junit.Assert;
import org.junit.Test;
import ulb.annotations.BugemonLevelUpRewardRandom;
import ulb.models.effect.Stat;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

public class BugemonLevelUpRewardServiceTest {
    private Injector getInjector() {
        return Guice.createInjector(new AbstractModule() {
            @Override
            protected void configure() {
                super.configure();
            }

            @Provides
            @BugemonLevelUpRewardRandom
            public Random getRandom() {
                // Seeded random should prevent heisentests, still there is a degree of randomness
                // involved in the validity of these tests.
                return new Random(0);
            }
        });
    }

    private int expectInt(float x) {
        Assert.assertEquals(Math.round(x), x, 0.00000001); // values should be exactly equal, but junit is unhappy with that idea
        return Math.round(x);
    }

    @Test
    public void canGenerateComboReward() {
        var service = getInjector().getInstance(BugemonLevelUpRewardService.class);
        var combo = service.generateRandomComboReward();

        Assert.assertNotNull(combo);
    }

    @Test
    public void comboRewardHasOneOrMoreRewards() {
        var service = getInjector().getInstance(BugemonLevelUpRewardService.class);
        var combo = service.generateRandomComboReward();

        Assert.assertNotEquals(0, combo.size());
    }

    @Test
    public void comboRewardPointsAddUpToTen() {
        var service = getInjector().getInstance(BugemonLevelUpRewardService.class);
        var combo = service.generateRandomComboReward();

        Assert.assertEquals(Integer.valueOf(10), combo.stream().map(x -> {
            if (x.getStat() == Stat.HP || x.getStat() == Stat.INITIATIVE) {
                return expectInt((float) x.getModifier() / 2);
            } else {
                return expectInt(x.getModifier());
            }
        }).reduce(0, Integer::sum));
    }

    @Test
    public void generatesThreeRewardsByDefault() {
        var service = getInjector().getInstance(BugemonLevelUpRewardService.class);
        var rewards = service.generateRewards();

        Assert.assertEquals(3, rewards.size());
    }
}
