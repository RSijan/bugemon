package ulb.services;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import org.junit.Test;
import ulb.PlayerState;

public class StarterBonusItemServiceTest {
    private Injector getInjector() {
        return Guice.createInjector(new AbstractModule() {});
    }

    @Test
    public void addingBonusItemsChangesStartingInventory() {
        var starterBonusItemService = getInjector().getInstance(StarterBonusItemService.class);
        var playerState = getInjector().getInstance(PlayerState.class);
    }
}
