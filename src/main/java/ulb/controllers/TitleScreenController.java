package ulb.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.scene.Scene;
import ulb.PlayerState;
import ulb.models.gameobject.GameObject;
import ulb.services.GameObjectService;
import ulb.services.PassiveSkillService;
import ulb.utils.Log;
import ulb.views.TitleScreenView;
import ulb.views.team.TeamManagementView;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller responsible for the main entry point of the application.
 * <p>
 * This class manages the initial user interface displayed upon launching the game.
 * It serves as a simple navigation hub, delegating user actions—such as starting
 * the team selection process, opening the Bugémon creator, or exiting the
 * application—to the {@link IMetaController}.
 * </p>
 */
@Singleton
public class TitleScreenController extends Controller<TitleScreenView> implements TitleScreenView.Listener {

    private final PassiveSkillService passiveSkillService;
    private final PlayerState playerState;
    private final GameObjectService gameObjectService;

    private List<GameObject> activeBonusItems = new ArrayList<>();

    private static final Log LOG = new Log(TitleScreenController.class);

    /**
     * Constructs a title screen controller by injecting the necessary dependencies.
     * Initializes the view and sets up the listener for handling title screen interactions.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @throws IOException if an error occurs during view initialization
     */
    @Inject
    public TitleScreenController(IMetaController metaController, PassiveSkillService passiveSkillService, PlayerState playerState, GameObjectService gameObjectService) throws IOException {
        super(metaController, new TitleScreenView());
        this.passiveSkillService = passiveSkillService;
        this.playerState = playerState;
        this.gameObjectService = gameObjectService;
        this.view.setListener(this);
    }

    @Override
    public void afterShow() {
        int quantity = passiveSkillService.getBonusStartingItemsQuantity();
        boolean hasSkill = quantity > 0;

        view.setTriggerButtonVisible(hasSkill);
        view.showBonusMenu(false);

        if (hasSkill) {
            URL objectsUrl = getClass().getResource(ulb.config.Config.OBJECT_LIST_PATH);
            if (objectsUrl != null) {
                List<GameObject> healingItems = gameObjectService.getAllGameObjects(objectsUrl).values().stream()
                        .filter(obj -> "soin".equals(obj.getCategory()))
                        .toList();

                view.populateBonusMenu(healingItems, quantity);
            }
        } else {
            removeAllBonusItems();
        }
    }

    @Override
    public void openBugedex() {
        this.metaController.openBugedex();
    }

    @Override
    public void applyBonusChoices() {
        List<GameObject> selectedItems = view.getSelectedBonusItems();
        playerState.setBonusItemsChoices(selectedItems);
        playerState.resetStartingInventory();

        String logMessage = selectedItems.stream()
                .map(GameObject::getName)
                .collect(Collectors.joining(" et ", "Objets bonus : [", "]"));

        LOG.log(logMessage);
    }

    private void removeAllBonusItems() {
        for (GameObject oldItem : activeBonusItems) {
            playerState.getInventory().removeGameObject(oldItem);
        }
        activeBonusItems.clear();
    }

    /**
     * Initiates team selection by delegating to the meta controller.
     */
    public void selectTeam() {
        this.metaController.selectTeam();
    }

    /**
     * Initiates adding a bugemon by delegating to the meta controller.
     */
    public void addBugemon() {
        this.metaController.addBugemon();
    }

    /**
     * Initiates team editing by delegating to the meta controller.
     */
    public void editTeams() {
        this.metaController.editTeams();
    }

    /**
     * Opens the skill tree menu
     */
    @Override
    public void accessSkillTree() {
        this.metaController.accessSkillTree();
    }

    /**
     * Quits the game by delegating to the meta controller.
     */
    public void quitGame() {
        this.metaController.quit();
    }
}