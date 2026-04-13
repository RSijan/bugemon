package ulb.controllers.skilltree;

import com.google.inject.Inject;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.skilltree.NodeType;
import ulb.services.SkillTreeFacade;
import ulb.utils.Coordinates;
import ulb.views.skilltree.SkillTreeView;


import java.util.stream.Stream;

/**
 * Controller for the Skill Tree screen.
 * <p>
 * This controller coordinates user interactions (left/right click on nodes),
 * maps model coordinates of nodes to shown view coordinates, asks the {@link SkillTreeFacade}
 * for node data, and updates the {@link SkillTreeView} accordingly.
 * </p>
 */
public class SkillTreeController extends Controller<SkillTreeView> {

    private final PlayerState playerState;
    private final SkillTreeFacade skillTreeFacade;
    Coordinates cursorPosition;

    /**
     * Constructs a base controller with the meta-controller and associated view.
     *
     * @param metaController  the meta-controller for managing scene transitions and game flow
     * @param view            the view associated with this controller
     * @param skillTreeFacade facade exposing skill tree data for the UI layer
     */
    @Inject
    public SkillTreeController(IMetaController metaController, SkillTreeView view, SkillTreeFacade skillTreeFacade, PlayerState playerState) {
        super(metaController, view);
        cursorPosition = null;
        this.skillTreeFacade = skillTreeFacade;
        this.view.setOnExitToTitle(this.metaController::returnTitleScreen);
        this.playerState = playerState;
        updateGrid();
    }

    @Override
    public void beforeShow() {
        updateCellTypes();
    }

    /**
     * Rebuilds the view grid using the current skill tree dimensions and then
     * refreshes node labels, styles, and visibility.
     */
    private void updateGrid() {
        view.resetGrid(skillTreeFacade.getWidth(), skillTreeFacade.getHeight(), this::onNodeLeftClicked, this::onNodeRightClicked);
        updateCellTypes();
    }

    /**
     * Converts model coordinates (which can include negative values) to view coordinates.
     *
     * @param model coordinates in model space
     * @return translated coordinates in view grid space
     */
    private Coordinates toView(Coordinates model) {
        return new Coordinates(model.getX() - skillTreeFacade.getMinX(), model.getY() - skillTreeFacade.getMinY());
    }

    /**
     * Converts view coordinates back to model coordinates.
     *
     * @param view coordinates in view grid space
     * @return translated coordinates in model space
     */
    private Coordinates toModel(Coordinates view) {
        return new Coordinates(view.getX() + skillTreeFacade.getMinX(), view.getY() + skillTreeFacade.getMinY());
    }

    /**
     * Maps a node type to its CSS style class used by the view.
     *
     * @param type logical node type
     * @return CSS class name to apply to the node button
     */
    private String getDefaultStyleClass(NodeType type) {
        return switch (type) {
            case EMPTY -> "node-empty";
            case ACTIVE -> "node-active";
            case ACCESSIBLE -> "node-accessible";
            case INACTIVE -> "node-inactive";
        };
    }

    /**
     * Updates a node button text and tooltip from the current model state.
     *
     * @param viewCoords target node coordinates in view space
     */
    private void setNodeTypeLabel(Coordinates viewCoords) {
        view.setNodeLabel(viewCoords.getX(), viewCoords.getY(), formatNodeLabel(viewCoords));
        view.setNodeTooltip(viewCoords.getX(), viewCoords.getY(), getDescription(viewCoords));
    }

    /**
     * Formats the text shown on a node button.
     *
     * @param viewCoords node coordinates in view button grid
     * @return a multi-line label containing node name and level progression
     */
    private String formatNodeLabel(Coordinates viewCoords) {
        return getCost(viewCoords) == 0 ? getName(viewCoords) : getName(viewCoords) + "\n" + "Niv. " + getCurrentLevel(viewCoords) + "/" + getMaxLevel(viewCoords) + " | " + "Coût : " + getCost(viewCoords);
    }

    /**
     * Refreshes only the tooltip description of a node.
     *
     * @param viewCoords node coordinates in view button grid
     */
    private void setNodeDescription(Coordinates viewCoords) {
        view.setNodeTooltip(viewCoords.getX(), viewCoords.getY(), getDescription(viewCoords));
    }

    /**
     * Refreshes the full node grid UI from the current skill tree state.
     * <p>
     * This method updates the points label, hides cells that do not correspond to
     * existing nodes, and for each visible node updates its text, tooltip, and CSS
     * class according to its current {@link NodeType}.
     * </p>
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
     * Rebuilds all connection lines between nodes and their prerequisites.
     * <p>
     * Existing lines are cleared first, then one line is drawn from each parent
     * node to each existing child node in the current grid.
     * </p>
     */
    private void updateLines() {
        view.clearLines();
        for (int x = 0; x < skillTreeFacade.getWidth(); x++) {
            for (int y = 0; y < skillTreeFacade.getHeight(); y++) {
                Coordinates nodeViewCoords = new Coordinates(x, y);
                if (isNoNodeAt(nodeViewCoords)) {
                    continue;
                }

                getParents(nodeViewCoords).forEach(parentViewCoords -> view.addLine(parentViewCoords, nodeViewCoords));
            }
        }
    }

    /**
     * Checks whether no node exists at the given coordinates.
     *
     * @param viewCoords coordinates in view space
     * @return {@code true} if there is no node at this position
     */
    private boolean isNodeEmpty(Coordinates viewCoords) {
        return isNoNodeAt(viewCoords);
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
        Coordinates target = new Coordinates(x, y);
        if (!isNodeAccessible(target)) return;
        cursorPosition = target;
        addPoint(target);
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
        Coordinates target = new Coordinates(x, y);
        if (getNodeType(target) != NodeType.ACTIVE) return;
        cursorPosition = target;
        removePoint(target);
    }

    /**
     * Determines whether the user can interact with a node for point allocation.
     *
     * @param viewCoords node coordinates in view space
     * @return {@code true} if the node is accessible or already active
     */
    private boolean isNodeAccessible(Coordinates viewCoords) {
        NodeType nodeType = getNodeType(viewCoords);
        return nodeType == NodeType.ACCESSIBLE || nodeType == NodeType.ACTIVE;
    }

    /**
     * Attempts to add one point to the specified node.
     * <p>
     * No action is performed if no points are available.
     * </p>
     *
     * @param viewCoords target node coordinates in view space
     */
    private void addPoint(Coordinates viewCoords) {
        if (getAvailablePoints() < getCost(viewCoords)) {
            return;
        }

        Coordinates modelCoords = toModel(viewCoords);
        if (skillTreeFacade.addPoint(modelCoords)) {
            updateCellTypes();
            updateLines();
        }
    }

    /**
     * Attempts to remove one point from the specified node.
     *
     * @param viewCoords target node coordinates in view space
     */
    private void removePoint(Coordinates viewCoords) {
        Coordinates modelCoords = toModel(viewCoords);
        if (skillTreeFacade.removePoint(modelCoords)) {
            updateCellTypes();
            updateLines();
        }
    }

    /**
     * Retrieves the current node type for the given position.
     *
     * @param viewCoords node coordinates in view space
     * @return current {@link NodeType} of the node
     */
    public NodeType getNodeType(Coordinates viewCoords) {
        return skillTreeFacade.getNodeType(toModel(viewCoords));
    }

    /**
     * Returns the display name of a node.
     *
     * @param viewCoords node coordinates in view space
     * @return node name
     */
    private String getName(Coordinates viewCoords) {
        return skillTreeFacade.getNodeName(toModel(viewCoords));
    }


    /**
     * Returns the tooltip description of a node.
     *
     * @param viewCoords node coordinates in view space
     * @return node description
     */
    private String getDescription(Coordinates viewCoords) {
        return skillTreeFacade.getNodeDescription(toModel(viewCoords));
    }

    /**
     * Checks whether a node exists at the given position.
     *
     * @param coordinates coordinates in view space
     * @return {@code true} if no node exists at this position
     */
    private boolean isNoNodeAt(Coordinates coordinates) {
        return !skillTreeFacade.hasNode(toModel(coordinates));
    }

    /**
     * Computes currently spendable points using the temporary total points value.
     *
     * @return available points, never negative
     */
    private int getAvailablePoints() {
        return Math.max(0, playerState.getSkillPoints() - skillTreeFacade.getUsedPoints());
    }

    /**
     * Returns the temporary total points used by this screen.
     *
     * @return total points budget
     */
    private int getTotalPoints() {
        return playerState.getSkillPoints();
    }

    /**
     * Retrieves current invested level for a node.
     *
     * @param coordinates node coordinates in view space
     * @return current level of the node
     */
    private int getCurrentLevel(Coordinates coordinates) {
        return skillTreeFacade.getCurrentLevel(toModel(coordinates));
    }

    /**
     * Retrieves maximum level for a node.
     *
     * @param coordinates node coordinates in view space
     * @return maximum level of the node
     */
    private int getMaxLevel(Coordinates coordinates) {
        return skillTreeFacade.getMaxLevel(toModel(coordinates));
    }

    /**
     * Retrieves the point cost of upgrading a node.
     *
     * @param coordinates node coordinates in view space
     * @return point cost of the node
     */
    private int getCost(Coordinates coordinates) {
        return skillTreeFacade.getCost(toModel(coordinates));
    }

    /**
     * Returns all prerequisite parent nodes for a given node.
     *
     * @param coordinates node coordinates in view space
     * @return stream of parent coordinates translated to view space
     */
    private Stream<Coordinates> getParents(Coordinates coordinates) {
        return skillTreeFacade.getNodeParentCoordinates(toModel(coordinates))
                .map(this::toView);
    }

    /**
     * Called after the screen is displayed to refresh branch lines once layout is ready.
     */
    @Override
    public void afterShow() {
        updateLines();
    }
}
