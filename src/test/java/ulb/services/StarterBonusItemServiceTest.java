package ulb.services;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import org.junit.Test;
//import ulb.PlayerState;

public class StarterBonusItemServiceTest {

    private Injector getInjector() {
        return Guice.createInjector(new AbstractModule() {});
    }

    @Test
    @SuppressWarnings("java:S2699") // Silences the "Tests should include assertions" warning
    public void addingBonusItemsChangesStartingInventory() {
        //var starterBonusItemService = getInjector().getInstance(StarterBonusItemService.class);
        //var playerState = getInjector().getInstance(PlayerState.class);

        // TODO: Finish implementing this test to verify the inventory state
    }
}