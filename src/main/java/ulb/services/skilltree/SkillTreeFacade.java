package ulb.services.skilltree;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.models.skilltree.NodeType;
import ulb.models.skilltree.SkillTree;
import ulb.utils.Coordinates;

import java.util.stream.Stream;

/**
 * The Facade exposing skill tree data to {@link ulb.controllers.skilltree.SkillTreeController}.
 * <p>
 * This class provides an API over the current player's {@link SkillTree}
 * and centralizes common queries (dimensions, node metadata, node type, graph links).
 * </p>
 */
@Singleton
public class SkillTreeFacade {

    private final SkillTree skillTree;

    /**
     * Creates a facade bound to the skill tree held in the current player state.
     *
     * @param playerState current player session state
     */
    @Inject
    public SkillTreeFacade(PlayerState playerState) {
        this.skillTree = playerState.getSkillTree();
    }

    /**
     * @return minimum model-space X coordinate used by the tree
     */
    public int getMinX() {
        return skillTree.getMinX();
    }

    /**
     * @return minimum model-space Y coordinate used by the tree
     */
    public int getMinY() {
        return skillTree.getMinY();
    }

    /**
     * @return number of columns required to display the whole tree
     */
    public int getWidth() {
        return skillTree.getTreeWidth();
    }

    /**
     * @return number of rows required to display the whole tree
     */
    public int getHeight() {
        return skillTree.getTreeHeight();
    }

    /**
     * Returns the node name at the given model coordinates.
     *
     * @param coordinates model-space coordinates
     * @return node name, or {@code null} if no node exists at these coordinates
     */
    public String getNodeName(Coordinates coordinates) {
        return skillTree.getNodeName(coordinates);
    }

    /**
     * Returns the node description at the given model coordinates.
     *
     * @param coordinates model-space coordinates
     * @return node description, or {@code null} if no node exists at these coordinates
     */
    public String getNodeDescription(Coordinates coordinates) {
        return skillTree.getNodeDescription(coordinates);
    }

    /**
     * Returns the current node state at the given model coordinates.
     *
     * @param coordinates model-space coordinates
     * @return node state, or {@link NodeType#EMPTY} if no node exists at these coordinates
     */
    public NodeType getNodeType(Coordinates coordinates) {
        return skillTree.getNodeType(coordinates);
    }

    /**
     * Returns parent coordinates for the node at the given model coordinates.
     *
     * @param coordinates model-space coordinates of the child node
     * @return stream of model-space parent coordinates; empty if node is missing or has no parents
     */
    public Stream<Coordinates> getNodeParentCoordinates(Coordinates coordinates) {
        return skillTree.getNodeParentCoordinates(coordinates);
    }

    /**
     * Checks whether a node exists at the given model coordinates.
     *
     * @param coordinates model-space coordinates
     * @return {@code true} if a node exists, otherwise {@code false}
     */
    public boolean hasNode(Coordinates coordinates) {
        return skillTree.hasNodeAt(coordinates);
    }

    public int getUsedPoints() {
        return skillTree.getUsedPoints();
    }

    public int getCurrentLevel(Coordinates coordinates) {
        return skillTree.getCurrentLevel(coordinates);
    }

    public int getMaxLevel(Coordinates coordinates) {
        return skillTree.getMaxLevel(coordinates);
    }

    public int getCost(Coordinates coordinates) {
        return skillTree.getCost(coordinates);
    }

    /**
     * Tries to spend one point on the node at the given model coordinates.
     *
     * @param coordinates model-space coordinates
     * @return {@code true} when the node level increased, otherwise {@code false}
     */
    public boolean addPoint(Coordinates coordinates) {
        return skillTree.addPoint(coordinates);
    }

    /**
     * Tries to refund one point from the node at the given model coordinates.
     *
     * @param coordinates model-space coordinates
     * @return {@code true} when the node level decreased, otherwise {@code false}
     */
    public boolean removePoint(Coordinates coordinates) {
        return skillTree.removePoint(coordinates);
    }
}

