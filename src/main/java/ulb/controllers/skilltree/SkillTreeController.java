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

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

public class SkillTreeController extends Controller<SkillTreeView> implements SkillTreeView.Listener {

    private static final int SKILL_TREE_WIDTH = 5;
    private static final int SKILL_TREE_HEIGHT = 4;
    private SkillTreeCoordMapper coordMapper;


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
        initializeCoordMapper(); // TODO needs to have a model

        updateGrid();
    }

    private void initializeCoordMapper(){
        //TODO get collection of all nodes coordinates form model
        List<Coordinates> allNodes = new ArrayList<>();
        allNodes.add(new Coordinates(0,0));
        allNodes.add(new Coordinates(2,4));
        allNodes.add(new Coordinates(-2,3));
        coordMapper = new SkillTreeCoordMapper(allNodes);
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

    private void setNodeTypeLabel(Coordinates viewCoords) {

        view.setNodeLabel(viewCoords.x, viewCoords.y, "Sample label");
        view.setNodeTooltip(viewCoords.x, viewCoords.y, getDescription(viewCoords));
    }

    private void setNodeDescription(Coordinates viewCoords) {
        view.setNodeTooltip(viewCoords.x, viewCoords.y, getDescription(viewCoords));
    }

    /**
     * Refreshes every cell's label, style and visibility according to the current
     * player position, cursor selection and accessibility rules.
     */
    private void updateCellTypes() {

        for (int x = 0; x < SKILL_TREE_WIDTH; x++) {
            for (int y = 0; y < SKILL_TREE_HEIGHT; y++) {
                Coordinates viewCoords = new Coordinates(x, y);

                // Hide cells that are not part of any generated branch.
                if (isNodeEmpty(viewCoords)) {
                    view.setNodeVisible(x, y, false);
                    continue;
                }
                view.setNodeVisible(x, y, true);

                if (cursorPosition != null && cursorPosition.equals(viewCoords)) {
                    // Keyboard / mouse cursor
                    //TODO hower and description
                    NodeType type = getNodeType(viewCoords);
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
            //TODO change when model is ready
            Coordinates previousViewNode = coordMapper.toView(new Coordinates(0,0));
            for (int x = 0; x < SKILL_TREE_WIDTH; x++) {
                for (int y = 1; y < SKILL_TREE_HEIGHT; y++) {
                    Coordinates currentViewNode = new Coordinates(x, y);
                    view.addLine(previousViewNode, currentViewNode);
                }
            }
    }


    private boolean isNodeEmpty(Coordinates viewCoords) {
        Coordinates modelCoords = coordMapper.toModel(viewCoords);
        //TODO: Temporary method to test Vie
        if (modelCoords.x == -2 && modelCoords.y == 0) return true;
        if (modelCoords.x == 2 && modelCoords.y == 0) return true;
        if (modelCoords.x == -1 && modelCoords.y == 0) return true;
        if (modelCoords.x == 1 && modelCoords.y == 0) return true;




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

    private boolean isNodeAccessible(Coordinates viewCoords){
        Coordinates modelCoords = coordMapper.toModel(viewCoords);
        return true;
    }



    public void addPoint(Coordinates viewCoords) {
        //TODO: Temporary method to test View
        System.out.println("add point at" + viewCoords);
        Coordinates modelCoords = coordMapper.toModel(viewCoords);
        System.out.println("add point at model" + modelCoords);
    }


    public void removePoint(Coordinates viewCoords) {
        //TODO: Temporary method to test View
        System.out.println("remove point at view " + viewCoords);
        Coordinates modelCoords = coordMapper.toModel(viewCoords);
        System.out.println("remove point at model" + modelCoords);
    }

    public NodeType getNodeType(Coordinates viewCoords){
        // TODO CHANGE
        Coordinates modelCoords = coordMapper.toModel(viewCoords);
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
    public String getName(Coordinates coordinates) {
        return "";
    }

    @Override
    public String getDescription(Coordinates coordinates) {
        Coordinates modelCoords = coordMapper.toModel(coordinates);
        return "Sample description";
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
