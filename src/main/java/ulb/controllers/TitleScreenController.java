package ulb.controllers;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.gameobject.GameObject;
import ulb.services.StarterBonusItemService;
import ulb.services.GameObjectService;
import ulb.services.skilltree.PassiveSkillService;
import ulb.views.TitleScreenView;

import java.io.IOException;
import java.net.URL;
import java.util.List;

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
    private final GameObjectService gameObjectService;
    private final StarterBonusItemService starterBonusItemService;

    /**
     * Constructs a title screen controller by injecting the necessary dependencies.
     * Initializes the view and sets up the listener for handling title screen interactions.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @throws IOException if an error occurs during view initialization
     */
    @Inject
    public TitleScreenController(IMetaController metaController, PassiveSkillService passiveSkillService, GameObjectService gameObjectService, StarterBonusItemService starterBonusItemService) throws IOException {
        super(metaController, new TitleScreenView());
        this.passiveSkillService = passiveSkillService;
        this.gameObjectService = gameObjectService;
        this.starterBonusItemService = starterBonusItemService;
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
        starterBonusItemService.applyBonusChoices(view.getSelectedBonusItems());
    }

    private void removeAllBonusItems() {
        starterBonusItemService.removeAllBonusItems();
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

    @Override
    public void playOnline() { this.metaController.playOnline();}

    /**
     * Quits the game by delegating to the meta controller.
     */
    public void quitGame() {
        this.metaController.quit();
    }
}