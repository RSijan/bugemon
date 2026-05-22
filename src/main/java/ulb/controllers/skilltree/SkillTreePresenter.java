package ulb.controllers.skilltree;

import ulb.PlayerState;
import ulb.models.skilltree.NodeType;
import ulb.services.skilltree.SkillTreeFacade;
import ulb.utils.Coordinates;
import ulb.views.skilltree.SkillTreeView;

import java.util.stream.Stream;

/**
 * Presenter for the Skill Tree screen.
 * Responsible for reading data from the model (facade/player state) and pushing
 * formatted updates and styles to the view. It isolates rendering logic such as
 * CSS class resolution, string formatting, and managing visual prerequisites lines.
 */
public class SkillTreePresenter {

    private final SkillTreeView view;
    private final SkillTreeFacade skillTreeFacade;
    private final PlayerState playerState;
    private final CoordinateMapper coordinateMapper;

    public SkillTreePresenter(SkillTreeView view, SkillTreeFacade skillTreeFacade, PlayerState playerState, CoordinateMapper coordinateMapper) {
        this.view = view;
        this.skillTreeFacade = skillTreeFacade;
        this.playerState = playerState;
        this.coordinateMapper = coordinateMapper;
    }

    /**
     * Refreshes the full node grid UI from the current skill tree state.
     * <p>
     * This method updates the points label, hides cells that do not correspond to
     * existing nodes, and for each visible node updates its text, tooltip, and CSS
     * class according to its current {@link NodeType}.
     * </p>
     * * @param cursorPosition The current position of the cursor in view coordinates,
     * used to update dynamic descriptions. Can be null.
     */
    public void updateCellTypes(Coordinates cursorPosition) {
        view.setPointsLabel(getAvailablePoints(), getTotalPoints());

        for (int x = 0; x < skillTreeFacade.getWidth(); x++) {
            for (int y = 0; y < skillTreeFacade.getHeight(); y++) {
                Coordinates viewCoords = new Coordinates(x, y);
                Coordinates modelCoords = coordinateMapper.toModel(viewCoords);

                // Hide cells that are not part of any generated branch.
                if (!skillTreeFacade.hasNode(modelCoords)) {
                    view.setNodeVisible(x, y, false);
                    continue;
                }
                view.setNodeVisible(x, y, true);

                NodeType type = skillTreeFacade.getNodeType(modelCoords);
                setNodeTypeLabel(viewCoords, modelCoords);

                if (cursorPosition != null && cursorPosition.equals(viewCoords)) {
                    setNodeDescription(viewCoords, modelCoords);
                }

                view.setCellStyleClass(x, y, getDefaultStyleClass(type));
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
    public void updateLines() {
        view.clearLines();
        for (int x = 0; x < skillTreeFacade.getWidth(); x++) {
            for (int y = 0; y < skillTreeFacade.getHeight(); y++) {
                Coordinates nodeViewCoords = new Coordinates(x, y);
                Coordinates modelCoords = coordinateMapper.toModel(nodeViewCoords);

                if (!skillTreeFacade.hasNode(modelCoords)) {
                    continue;
                }

                getParents(modelCoords).forEach(parentViewCoords -> view.addLine(parentViewCoords, nodeViewCoords));
            }
        }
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
     * @param viewCoords  target node coordinates in view space
     * @param modelCoords target node coordinates in model space
     */
    private void setNodeTypeLabel(Coordinates viewCoords, Coordinates modelCoords) {
        view.setNodeLabel(viewCoords.getX(), viewCoords.getY(), formatNodeLabel(modelCoords));
        view.setNodeTooltip(viewCoords.getX(), viewCoords.getY(), skillTreeFacade.getNodeDescription(modelCoords));
    }

    /**
     * Formats the text shown on a node button.
     *
     * @param modelCoords node coordinates in the model space
     * @return a multi-line label containing node name and level progression
     */
    private String formatNodeLabel(Coordinates modelCoords) {
        int cost = skillTreeFacade.getCost(modelCoords);
        String name = skillTreeFacade.getNodeName(modelCoords);

        if (cost == 0) {
            return name;
        } else {
            int currentLvl = skillTreeFacade.getCurrentLevel(modelCoords);
            int maxLvl = skillTreeFacade.getMaxLevel(modelCoords);
            return name + "\n" + "Niv. " + currentLvl + "/" + maxLvl;
        }
    }

    /**
     * Refreshes only the tooltip description of a node.
     *
     * @param viewCoords  target node coordinates in view space
     * @param modelCoords target node coordinates in model space
     */
    private void setNodeDescription(Coordinates viewCoords, Coordinates modelCoords) {
        view.setNodeTooltip(viewCoords.getX(), viewCoords.getY(), skillTreeFacade.getNodeDescription(modelCoords));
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
     * Returns all prerequisite parent nodes for a given node.
     *
     * @param modelCoords node coordinates in model space
     * @return stream of parent coordinates translated to view space
     */
    private Stream<Coordinates> getParents(Coordinates modelCoords) {
        return skillTreeFacade.getNodeParentCoordinates(modelCoords)
                .map(coordinateMapper::toView);
    }
}