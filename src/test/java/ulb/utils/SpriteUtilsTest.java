package ulb.utils;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import ulb.models.bugemon.Bugemon;

public class SpriteUtilsTest {
    @Test
    public void bugemonsAreLoaded() throws Exception {
        List<String> bugemons = SpriteUtils.loadBugemonsSprites();
        Assert.assertEquals(24, bugemons.size());
    }

    @Test
    public void bugemonsAreLoadedFromRightResource() throws Exception {
        List<String> defaultBugemons = SpriteUtils.loadBugemonsSprites();
        List<String> bugemons = SpriteUtils.loadBugemonsSprites(getClass().getResource("/ulb/assets/png"));
        Assert.assertEquals(defaultBugemons.size(), bugemons.size());
        Assert.assertEquals(new HashSet<>(defaultBugemons), new HashSet<>(bugemons));
    }

    @Test
    public void bugemonLoadingFailsWithInvalidURL() {
        Assert.assertThrows(Exception.class, () -> SpriteUtils.loadBugemonsSprites(null));
    }

    @Test
    public void randomBugemonsAreRightAmount() throws Exception {
        for (int i = 0; i < 10; i++) {
            Assert.assertEquals(i, SpriteUtils.getRandomBugemonsSprites(i).size());
        }
    }

    @Test
    public void randomBugemonsAreDistinct() throws Exception {
        List<String> randomBugemon = SpriteUtils.getRandomBugemonsSprites(3);
        Assert.assertEquals(new ArrayList<>(randomBugemon), randomBugemon.stream().distinct().collect(Collectors.toList()));
    }

    @Test
    public void tooManyRandomBugemonsThrow() {
        Assert.assertThrows(Exception.class, () -> SpriteUtils.getRandomBugemonsSprites(25));
    }
}
