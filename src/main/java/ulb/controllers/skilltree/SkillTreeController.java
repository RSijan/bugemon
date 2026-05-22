package ulb.controllers.skilltree;

import com.google.inject.Inject;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.skilltree.NodeType;
import ulb.services.skilltree.SkillTreeFacade;
import ulb.utils.Coordinates;
import ulb.views.skilltree.SkillTreeView;

/**
 * Controller for the Skill Tree screen.
 * This controller focuses solely on coordinating user interactions (left/right click)
 * and enforcing business logic regarding point allocations. It relies on the
 * {@link SkillTreePresenter} to translate the resulting model changes onto the view.
 */
public class SkillTreeController extends Controller<SkillTreeView> {

    private final PlayerState playerState;
    private final SkillTreeFacade skillTreeFacade;
    private final SkillTreePresenter presenter;
    private final CoordinateMapper coordinateMapper;

    private Coordinates cursorPosition;

    /**
     * Constructs a base controller with the meta-controller and associated view.
     *
     * @param metaController  the meta-controller for managing scene transitions and game flow
     * @param view            the view associated with this controller
     * @param skillTreeFacade facade exposing skill tree data for the UI layer
     * @param playerState     state representing the player's skills and progression
     */
    @Inject
    public SkillTreeController(IMetaController metaController, SkillTreeView view, SkillTreeFacade skillTreeFacade, PlayerState playerState) {
        super(metaController, view);
        this.skillTreeFacade = skillTreeFacade;
        this.playerState = playerState;
        this.cursorPosition = null;

        // Instantiating helpers
        this.coordinateMapper = new CoordinateMapper(skillTreeFacade);
        this.presenter = new SkillTreePresenter(view, skillTreeFacade, playerState, coordinateMapper);

        this.view.setOnExitToTitle(this.metaController::returnTitleScreen);

        // Initializes the grid view with current dimensions and registers click handlers
        this.view.resetGrid(skillTreeFacade.getWidth(), skillTreeFacade.getHeight(), this::onNodeLeftClicked, this::onNodeRightClicked);
        this.presenter.updateCellTypes(cursorPosition);
    }

    @Override
    public void beforeShow() {
        presenter.updateCellTypes(cursorPosition);
    }

    /**
     * Called after the screen is displayed to refresh branch lines once layout is ready.
     */
    @Override
    public void afterShow() {
        presenter.updateLines();
    }

    /**
     * Handles left-click on a node.
     * <p>
     * If the node is accessible, it becomes the cursor target and the controller
     * attempts to add a point to it.
     * </p>
     *
     * @param x node x coordinate in view space
     * @param y node y coordinate in view space
     */
    private void onNodeLeftClicked(int x, int y) {
        Coordinates viewCoords = new Coordinates(x, y);
        Coordinates modelCoords = coordinateMapper.toModel(viewCoords);

        if (!isNodeAccessible(modelCoords)) return;

        cursorPosition = viewCoords;
        addPoint(modelCoords);
    }

    /**
     * Handles right-click on a node.
     * <p>
     * Points can only be removed from currently active nodes.
     * </p>
     *
     * @param x node x coordinate in view space
     * @param y node y coordinate in view space
     */
    private void onNodeRightClicked(int x, int y) {
        Coordinates viewCoords = new Coordinates(x, y);
        Coordinates modelCoords = coordinateMapper.toModel(viewCoords);

        if (skillTreeFacade.getNodeType(modelCoords) != NodeType.ACTIVE) return;

        cursorPosition = viewCoords;
        removePoint(modelCoords);
    }

    /**
     * Determines whether the user can interact with a node for point allocation.
     *
     * @param modelCoords node coordinates in model space
     * @return {@code true} if the node is accessible or already active
     */
    private boolean isNodeAccessible(Coordinates modelCoords) {
        NodeType nodeType = skillTreeFacade.getNodeType(modelCoords);
        return nodeType == NodeType.ACCESSIBLE || nodeType == NodeType.ACTIVE;
    }

    /**
     * Attempts to add one point to the specified node.
     * <p>
     * No action is performed if no points are available.
     * </p>
     *
     * @param modelCoords target node coordinates in model space
     */
    private void addPoint(Coordinates modelCoords) {
        int availablePoints = Math.max(0, playerState.getSkillPoints() - skillTreeFacade.getUsedPoints());
        if (availablePoints < skillTreeFacade.getCost(modelCoords)) {
            return;
        }

        if (skillTreeFacade.addPoint(modelCoords)) {
            presenter.updateCellTypes(cursorPosition);
            presenter.updateLines();
        }
    }

    /**
     * Attempts to remove one point from the specified node.
     *
     * @param modelCoords target node coordinates in model space
     */
    private void removePoint(Coordinates modelCoords) {
        if (skillTreeFacade.removePoint(modelCoords)) {
            presenter.updateCellTypes(cursorPosition);
            presenter.updateLines();
        }
    }
}