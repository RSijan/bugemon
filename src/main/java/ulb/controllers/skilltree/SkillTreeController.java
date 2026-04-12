package ulb.controllers.skilltree;

import com.google.inject.Inject;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.skilltree.NodeType;
import ulb.services.SkillTreeFacade;
import ulb.utils.Coordinates;
import ulb.views.skilltree.SkillTreeView;


import java.util.stream.Stream;

public class SkillTreeController extends Controller<SkillTreeView>{
    private static final int TEMP_TOTAL_POINTS = 20; //TODO temporary hardcodeded value

    private final SkillTreeFacade skillTreeFacade;
    Coordinates cursorPosition;

    /**
     * Constructs a base controller with the meta-controller and associated view.
     *
     * @param metaController the meta-controller for managing scene transitions and game flow
     * @param view           the view associated with this controller
     * @param skillTreeFacade facade exposing skill tree data for the UI layer
     */
    @Inject
    public SkillTreeController(IMetaController metaController, SkillTreeView view, SkillTreeFacade skillTreeFacade) {
        super(metaController, view);
        cursorPosition = null;
        this.skillTreeFacade = skillTreeFacade;
        this.view.setOnExitToTitle(this.metaController::returnTitleScreen);
        updateGrid();
    }

    private void updateGrid() {
        view.resetGrid(skillTreeFacade.getWidth(), skillTreeFacade.getHeight(), this::onNodeLeftClicked, this::onNodeRightClicked);
        updateCellTypes();
    }

    private Coordinates toView(Coordinates model) {
        return new Coordinates(model.x - skillTreeFacade.getMinX(), model.y - skillTreeFacade.getMinY());
    }

    private Coordinates toModel(Coordinates view) {
        return new Coordinates(view.x + skillTreeFacade.getMinX(), view.y + skillTreeFacade.getMinY());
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
        view.setNodeLabel(viewCoords.x, viewCoords.y, formatNodeLabel(viewCoords));
        view.setNodeTooltip(viewCoords.x, viewCoords.y, getDescription(viewCoords));
    }

    private String formatNodeLabel(Coordinates viewCoords) {
        return getName(viewCoords) + "\n" + getCurrentLevel(viewCoords) + "/" + getMaxLevel(viewCoords);
    }

    private void setNodeDescription(Coordinates viewCoords) {
        view.setNodeTooltip(viewCoords.x, viewCoords.y, getDescription(viewCoords));
    }

    /**
     * Refreshes every cell's label, style and visibility according to the current
     * player position, cursor selection and accessibility rules.
     */
    private void updateCellTypes() {
        view.setPointsLabel(getAvailablePoints(), getTotalPoints());

        for (int x = 0; x < skillTreeFacade.getWidth(); x++) {
            for (int y = 0; y < skillTreeFacade.getHeight(); y++) {
                Coordinates viewCoords = new Coordinates(x, y);

                // Hide cells that are not part of any generated branch.
                if (isNodeEmpty(viewCoords)) {
                    view.setNodeVisible(x, y, false);
                    continue;
                }
                view.setNodeVisible(x, y, true);

                if (cursorPosition != null && cursorPosition.equals(viewCoords)) {
                    NodeType type = getNodeType(viewCoords);
                    setNodeTypeLabel(viewCoords);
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
        for (int x = 0; x < skillTreeFacade.getWidth(); x++) {
            for (int y = 0; y < skillTreeFacade.getHeight(); y++) {
                Coordinates nodeViewCoords = new Coordinates(x, y);
                if (!exists(nodeViewCoords)) {
                    continue;
                }

                getParents(nodeViewCoords).forEach(parentViewCoords -> view.addLine(parentViewCoords, nodeViewCoords));
            }
        }
    }

    private boolean isNodeEmpty(Coordinates viewCoords) {
        return !exists(viewCoords);
    }

    private void onNodeLeftClicked(int x, int y) {
        Coordinates target = new Coordinates(x, y);
        if (!isNodeAccessible(target)) return;
        cursorPosition = target;
        addPoint(target);
    }

    private void onNodeRightClicked(int x, int y) {
        Coordinates target = new Coordinates(x, y);
        if (getNodeType(target) != NodeType.ACTIVE) return;
        cursorPosition = target;
        removePoint(target);
    }

    private boolean isNodeAccessible(Coordinates viewCoords){
        NodeType nodeType = getNodeType(viewCoords);
        return nodeType == NodeType.ACCESSIBLE || nodeType == NodeType.ACTIVE;
    }

    private void addPoint(Coordinates viewCoords) {
        if (getAvailablePoints() <= 0) {
            return;
        }

        Coordinates modelCoords = toModel(viewCoords);
        if (skillTreeFacade.addPoint(modelCoords)) {
            updateCellTypes();
            updateLines();
        }
    }

    private void removePoint(Coordinates viewCoords) {
        Coordinates modelCoords = toModel(viewCoords);
        if (skillTreeFacade.removePoint(modelCoords)) {
            updateCellTypes();
            updateLines();
        }
    }

    public NodeType getNodeType(Coordinates viewCoords){
        return skillTreeFacade.getNodeType(toModel(viewCoords));
    }

    private String getName(Coordinates viewCoords) {
        return skillTreeFacade.getNodeName(toModel(viewCoords));
    }


    private String getDescription(Coordinates viewCoords) {
        return skillTreeFacade.getNodeDescription(toModel(viewCoords));
    }

    private boolean exists(Coordinates coordinates) {
        return skillTreeFacade.hasNode(toModel(coordinates));
    }

    private int getAvailablePoints() {
        return Math.max(0, TEMP_TOTAL_POINTS - skillTreeFacade.getUsedPoints());
    }

    private int getTotalPoints() {
        return TEMP_TOTAL_POINTS;
    }

    private int getCurrentLevel(Coordinates coordinates) {
        return skillTreeFacade.getCurrentLevel(toModel(coordinates));
    }

    private int getMaxLevel(Coordinates coordinates) {
        return skillTreeFacade.getMaxLevel(toModel(coordinates));
    }

    private int getCost(Coordinates coordinates) {
        return skillTreeFacade.getCost(toModel(coordinates));
    }

    private Stream<Coordinates> getParents(Coordinates coordinates) {
        return skillTreeFacade.getNodeParentCoordinates(toModel(coordinates))
                .map(this::toView);
    }

    @Override
    public void afterShow() {
        updateLines();
    }
}
