package ulb.utils;

import org.junit.Assert;
import org.junit.Test;

import java.util.List;
import java.util.stream.Collectors;
import ulb.models.bugemon.Bugemon;

public class SpriteUtilsTest {
    @Test
    public void bugemonsAreLoaded() throws Exception {
        List<Bugemon> bugemons = SpriteUtils.loadBugemonsSprites();
        Assert.assertEquals(24, bugemons.size());
    }

    @Test
    public void bugemonsAreLoadedFromRightResource() throws Exception {
        List<Bugemon> defaultBugemons = SpriteUtils.loadBugemonsSprites();
        List<Bugemon> bugemons = SpriteUtils.loadBugemonsSprites(getClass().getResource("/ulb/assets/png"));
        Assert.assertEquals(defaultBugemons.size(), bugemons.size());
        Assert.assertEquals(defaultBugemons.stream().map(Bugemon::getImagePath).collect(Collectors.toSet()),
                bugemons.stream().map(Bugemon::getImagePath).collect(Collectors.toSet()));
    }

    @Test
    public void bugemonLoadingFailsWithInvalidURL() {
        Assert.assertThrows(Exception.class, () -> SpriteUtils.loadBugemonsSprites(null));
    }

    @Test
    public void randomBugemonsAreRightAmount() throws Exception {
        for (int i = 0; i < 10; i++) {
            Assert.assertEquals(i, SpriteUtils.getRandomBugemons(i).size());
        }
    }

    @Test
    public void randomBugemonsAreDistinct() throws Exception {
        List<Bugemon> randomBugemon = SpriteUtils.getRandomBugemons(3);
        Assert.assertEquals(randomBugemon.stream().map(Bugemon::getImagePath).collect(Collectors.toList()),
                randomBugemon.stream().map(Bugemon::getImagePath).distinct().collect(Collectors.toList()));
    }

    @Test
    public void tooManyRandomBugemonsThrow() {
        Assert.assertThrows(Exception.class, () -> SpriteUtils.getRandomBugemons(25));
    }
}
