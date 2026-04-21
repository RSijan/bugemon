package ulb.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.controllers.TitleScreenController;
import ulb.models.gameobject.GameObject;
import ulb.utils.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class responsible for managing the selection of bonus items on the title screen.
 */
@Singleton
public class StarterBonusItemService {

    private final PlayerState playerState;
    private final List<GameObject> activeBonusItems = new ArrayList<>();
    private static final Log LOG = new Log(TitleScreenController.class);

    @Inject
    public StarterBonusItemService(PlayerState playerState) {
        this.playerState = playerState;
    }

    /**
     * Applies the selected bonus items to the player's inventory.
     * @param selectedItems list of bonus items selected by the player
     */
    public void applyBonusChoices(List<GameObject> selectedItems) {
        playerState.setBonusItemsChoices(selectedItems);
        playerState.resetStartingInventory();

        String logMessage = selectedItems.stream()
                .map(GameObject::getName)
                .collect(Collectors.joining(" et ", "Objets bonus : [", "]"));

        LOG.log(logMessage);
    }

    /**
     * Removes all bonus items from the player's inventory.
     */
    public void removeAllBonusItems() {
        for (GameObject oldItem : activeBonusItems) {
            playerState.getInventory().removeGameObject(oldItem);
        }
        activeBonusItems.clear();
    }
}
