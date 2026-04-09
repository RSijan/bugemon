package ulb.controllers.skilltree;

import com.google.inject.Inject;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.controllers.reward.FloorRewardScreenController;
import ulb.models.floorgenerator.Coordinates;
import ulb.models.floorgenerator.FloorGrid;
import ulb.models.skilltree.NodeType;
import ulb.models.tower.Floor;
import ulb.models.tower.RoomType;
import ulb.views.skilltree.SkillTreeView;
import ulb.views.tower.TowerFloorView;

import java.util.List;
import java.util.stream.Stream;

public class SkillTreeController extends Controller<SkillTreeView> implements SkillTreeView.Listener {

    private static final int SKILL_TREE_WIDTH = 4;
    private static final int SKILL_TREE_HEIGHT = 3;

    Coordinates cursorPosition = null;

    /**
     * Constructs a base controller with the meta controller and associated view.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @param view           the view associated with this controller
     */
    @Inject
    public SkillTreeController(IMetaController metaController, SkillTreeView view) {
        super(metaController, view);
        cursorPosition = null;

        updateGrid();
    }

    private void updateGrid() {
        view.resetGrid(SKILL_TREE_WIDTH, SKILL_TREE_HEIGHT, this::onNodeLeftClicked, this::onNodeRightClicked);
        updateCellTypes();
    }


    /**
     * CSS class for a cell that is NOT currently reachable from the player.
     */
    private String getDefaultStyleClass(NodeType type) {
        return switch (type) {
            case EMPTY -> "node-empty";
            case ACTIVE -> "node-active";
            case ACCESSIBLE -> "node-accessible";
            case INACTIVE -> "node-inactive";
        };
    }

    private void setNodeTypeLabel(int x, int y) {
        view.setNodeLabel(x, y, "Sample label");
    }

    /**
     * Refreshes every cell's label, style and visibility according to the current
     * player position, cursor selection and accessibility rules.
     */
    private void updateCellTypes() {

        for (int x = 0; x < SKILL_TREE_WIDTH; x++) {
            for (int y = 0; y < SKILL_TREE_HEIGHT; y++) {
                Coordinates coords = new Coordinates(x, y);

                // Hide cells that are not part of any generated branch.
                if (isNodeEmpty(coords)) {
                    view.setNodeVisible(x, y, false);
                    continue;
                }
                view.setNodeVisible(x, y, true);

                if (cursorPosition != null && cursorPosition.equals(coords)) {
                    // Keyboard / mouse cursor
                    //TODO hower and description
                    NodeType type = getNodeType(coords);
                    setNodeTypeLabel(x, y);
                    view.setCellStyleClass(x, y, getDefaultStyleClass(type));

                } else {
                    // Normal cell
                    NodeType type = getNodeType(coords);
                    setNodeTypeLabel(x, y);
                    view.setCellStyleClass(x, y, getDefaultStyleClass(type));
                }
            }
        }
    }

    private boolean isNodeEmpty(Coordinates coordinates) {
        //TODO: Temporary method to test View
        return false;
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

    private boolean isNodeAccessible(Coordinates coordinates){
        return true;
    }



    public void addPoint(Coordinates coordinates) {
        //TODO: Temporary method to test View
        System.out.println("add point at" + coordinates);
    }


    public void removePoint(Coordinates coordinates) {
        //TODO: Temporary method to test View
        System.out.println("remove point at " + coordinates);
    }

    public NodeType getNodeType(Coordinates coordinates){
        // TODO CHANGE
        return switch (coordinates.y) {
            case 0 -> switch (coordinates.x) {
                case 0 -> NodeType.ACTIVE;
                default -> NodeType.EMPTY;
            };
            case 1 -> switch (coordinates.y) {
                case -1 -> NodeType.ACTIVE;
                case 0 -> NodeType.ACTIVE;
                default -> NodeType.ACCESSIBLE;
            };
            case 2 -> switch (coordinates.y) {
                case 0 -> NodeType.ACCESSIBLE;
                default -> NodeType.EMPTY;
            };
            case 3 -> switch (coordinates.y) {
                case 0 -> NodeType.EMPTY;
                default -> NodeType.EMPTY;
            };
            default -> NodeType.EMPTY;
        };
    }


    @Override
    public String getName(Coordinates coordinates) {
        return "";
    }

    @Override
    public String getDescription(Coordinates coordinates) {
        return "";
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
        return null;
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
        return Stream.empty();
    }
}
