package ulb.models.skilltree;

import org.junit.Before;
import org.junit.Test;
import ulb.PlayerState;
import ulb.repositories.GameObjectRepository;
import ulb.repositories.SkillTreeRepository;
import ulb.services.GameObjectService;
import ulb.services.skilltree.SkillTreeService;

import org.junit.Assert;

public class SkillPointTest {

    private PlayerState playerState;

    @Before
    public void setUp() {
        GameObjectRepository gameObjectRepository = new GameObjectRepository();
        SkillTreeRepository skillTreeRepository   = new SkillTreeRepository();
        SkillTreeBuilder skillTreeBuilder = new SkillTreeBuilder();
        GameObjectService gameObjectService = new GameObjectService(gameObjectRepository);
        SkillTreeService skillTreeService   = new SkillTreeService(skillTreeRepository, skillTreeBuilder);

        playerState = new PlayerState(gameObjectService, skillTreeService);
    }

    @Test
    public void testInitialSkillPointsAreZero() {
        Assert.assertEquals("A new player should start with 0 skill points",
                0, playerState.getSkillPoints());
    }

    @Test
    public void testEarnOneSkillPoint() {
        playerState.earnSKillPoint();

        Assert.assertEquals("Defeating one boss should award exactly 1 skill point",
                1, playerState.getSkillPoints());
    }

    @Test
    public void testEarnSkillPointIsAdditive() {
        playerState.earnSKillPoint();
        playerState.earnSKillPoint();
        playerState.earnSKillPoint();

        Assert.assertEquals("Each boss defeat should award 1 point (3 bosses → 3 points)",
                3, playerState.getSkillPoints());
    }

    @Test
    public void testMultipleEarningsStackCorrectly() {
        // Earn points in multiple batches
        for (int i = 0; i < 5; i++) {
            playerState.earnSKillPoint();
        }

        Assert.assertEquals("Earning 5 skill points should result in exactly 5 points",
                5, playerState.getSkillPoints());
    }

    @Test
    public void testSkillPointsDoNotDecreaseUnexpectedly() {
        int initialPoints = playerState.getSkillPoints();
        playerState.earnSKillPoint();
        int afterEarn = playerState.getSkillPoints();

        Assert.assertTrue("Earning a skill point should increase the total",
                afterEarn > initialPoints);
    }
}