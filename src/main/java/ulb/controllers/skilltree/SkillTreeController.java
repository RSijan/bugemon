package ulb.controllers.skilltree;

import com.google.inject.Inject;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.skilltree.NodeType;
import ulb.utils.Coordinates;
import ulb.views.skilltree.SkillTreeView;


import java.util.stream.Stream;

public class SkillTreeController extends Controller<SkillTreeView> implements SkillTreeView.Listener {

    private final PlayerState playerState;


    Coordinates cursorPosition = null;

    /**
     * Constructs a base controller with the meta controller and associated view.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @param view           the view associated with this controller
     * @param playerState    the player's state, including skill tree information
     */
    @Inject
    public SkillTreeController(IMetaController metaController, SkillTreeView view, PlayerState playerState) {
        super(metaController, view);
        cursorPosition = null;
        this.playerState = playerState;
        updateGrid();
    }

    private void updateGrid() {
        view.resetGrid(playerState.getSkillTreeWidth(), playerState.getSkillTreeHeight(), this::onNodeLeftClicked, this::onNodeRightClicked);
        updateCellTypes();
    }


    // model -> view (always non-negative)
    public Coordinates toView(Coordinates model) {
        return new Coordinates(model.x - playerState.getSkillTreeMinX(), model.y - playerState.getSkillTreeMinY());
    }

    // view -> model
    public Coordinates toModel(Coordinates view) {
        return new Coordinates(view.x + playerState.getSkillTreeMinX(), view.y + playerState.getSkillTreeMinY());
    }

    /**
     * CSS class for a cell that is NOT currently reachable from the player.
     */
    private String getDefaultStyleClass(NodeType type) {
        //todo use ploymorphysm
        return switch (type) {
            case EMPTY -> "node-empty";
            case ACTIVE -> "node-active";
            case ACCESSIBLE -> "node-accessible";
            case INACTIVE -> "node-inactive";
        };
    }

    private void setNodeTypeLabel(Coordinates viewCoords) {
        view.setNodeLabel(viewCoords.x, viewCoords.y, getName(viewCoords));
        view.setNodeTooltip(viewCoords.x, viewCoords.y, getDescription(viewCoords)); //TODO do i need this HERE?
    }

    private void setNodeDescription(Coordinates viewCoords) {
        view.setNodeTooltip(viewCoords.x, viewCoords.y, getDescription(viewCoords));
    }

    /**
     * Refreshes every cell's label, style and visibility according to the current
     * player position, cursor selection and accessibility rules.
     */
    private void updateCellTypes() {

        for (int x = 0; x < playerState.getSkillTreeWidth(); x++) {
            for (int y = 0; y < playerState.getSkillTreeHeight(); y++) {
                Coordinates viewCoords = new Coordinates(x, y);

                // Hide cells that are not part of any generated branch.
                if (isNodeEmpty(viewCoords)) {
                    view.setNodeVisible(x, y, false);
                    continue;
                }
                view.setNodeVisible(x, y, true);

                if (cursorPosition != null && cursorPosition.equals(viewCoords)) {
                    NodeType type = getNodeType(viewCoords); //TODO maybe polymorphism
                    setNodeDescription(viewCoords);
                    view.setCellStyleClass(x, y, getDefaultStyleClass(type));

                } else {
                    // Normal cell
                    NodeType type = getNodeType(viewCoords);
                    setNodeTypeLabel(viewCoords);
                    view.setCellStyleClass(x, y, getDefaultStyleClass(type));
                }
            }
        }
    }

    /**
     * Updates the visual representation of branches on the grid by drawing lines
     * connecting the cells in each branch.
     */
    private void updateLines() {
        view.clearLines();
        for (int x = 0; x < playerState.getSkillTreeWidth(); x++) {
            for (int y = 0; y < playerState.getSkillTreeHeight(); y++) {
                Coordinates nodeViewCoords = new Coordinates(x, y);
                if (!Boolean.TRUE.equals(exists(nodeViewCoords))) {
                    continue;
                }

                getParents(nodeViewCoords).forEach(parentViewCoords -> view.addLine(parentViewCoords, nodeViewCoords));
            }
        }
    }


    private boolean isNodeEmpty(Coordinates viewCoords) {
        return !Boolean.TRUE.equals(exists(viewCoords));
    }




    private void onNodeLeftClicked(int x, int y) {
        Coordinates target = new Coordinates(x, y);
        if (!isNodeAccessible(target)) return;
        cursorPosition = target;
        addPoint(target);
    }

    private void onNodeRightClicked(int x, int y) {
        Coordinates target = new Coordinates(x, y);
        if (!isNodeAccessible(target)) return;
        cursorPosition = target;
        removePoint(target);
    }

    private boolean isNodeAccessible(Coordinates viewCoords){
        Coordinates modelCoords = toModel(viewCoords);
        return true;
    }



    public void addPoint(Coordinates viewCoords) {
        //TODO: Temporary method to test View
        System.out.println("add point at" + viewCoords);
        Coordinates modelCoords = toModel(viewCoords);
        System.out.println("add point at model" + modelCoords);
    }


    public void removePoint(Coordinates viewCoords) {
        //TODO: Temporary method to test View
        System.out.println("remove point at view " + viewCoords);
        Coordinates modelCoords = toModel(viewCoords);
        System.out.println("remove point at model" + modelCoords);
    }

    public NodeType getNodeType(Coordinates viewCoords){
        // TODO CHANGE
        Coordinates modelCoords = toModel(viewCoords);
        return switch (modelCoords.y) {
            case 0 -> switch (modelCoords.x) {
                case 0 -> NodeType.ACTIVE;
                default -> NodeType.EMPTY;
            };
            case 1 -> switch (modelCoords.y) {
                case -1 -> NodeType.ACTIVE;
                case 0 -> NodeType.ACTIVE;
                default -> NodeType.ACCESSIBLE;
            };
            case 2 -> switch (modelCoords.y) {
                case 0 -> NodeType.ACCESSIBLE;
                default -> NodeType.EMPTY;
            };
            case 3 -> switch (modelCoords.y) {
                case 0 -> NodeType.EMPTY;
                default -> NodeType.EMPTY;
            };
            default -> NodeType.EMPTY;
        };
    }

    @Override
    public void afterShow() {
        updateLines();
        //view.setupKeyboard(this::handleKeyPress); TODO Check if this is needed

    }


    @Override
    public String getName(Coordinates viewCoords) {
        return playerState.getSkillTreeNodeName(toModel(viewCoords));
    }

    @Override
    public String getDescription(Coordinates viewCoords) {
        return playerState.getSkillTreeNodeDescription(toModel(viewCoords));
    }

    @Override
    public Boolean isActive(Coordinates coordinates) {
        return null;
    }

    @Override
    public Boolean isAvailable(Coordinates coordinates) {
        return null;
    }

    @Override
    public Boolean isBlocked(Coordinates coordinates) {
        return null;
    }

    @Override
    public Boolean exists(Coordinates coordinates) {
        return playerState.hasSkillTreeNode(toModel(coordinates));
    }




    @Override
    public int getAvailablePoints() {
        return 0;
    }

    @Override
    public int getTotalPoints() {
        return 0;
    }

    @Override
    public int getCurrentLevel(Coordinates coordinates) {
        return 0;
    }

    @Override
    public int getMaxLevel(Coordinates coordinates) {
        return 0;
    }

    @Override
    public int getCost(Coordinates coordinates) {
        return 0;
    }

    @Override
    public Stream<Coordinates> getParents(Coordinates coordinates) {
        return playerState.getSkillTreeNodeParentCoordinates(toModel(coordinates))
                .map(this::toView);
    }
}
