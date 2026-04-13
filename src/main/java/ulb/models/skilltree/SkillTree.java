package ulb.models.skilltree;

import ulb.utils.Coordinates;

import java.util.*;
import java.util.stream.Stream;

import static ulb.config.Config.SKILLTREE_ROOT_NODE_ID;

/**
 * Manages the skill tree structure and state for a player.
 * <p>
 * This class maintains a collection of skill tree nodes, manages their states,
 * prerequisites, and layout calculations. It provides methods to traverse the tree,
 * add/remove skill points, and query node information.
 * </p>
 */
public class SkillTree {
    private final Map<String, Node> nodesById;
    private Node root;
    private int minX;
    private int minY;
    private int width;
    private int height;

    /**
     * Constructs a SkillTree from a list of raw nodes.
     * <p>
     * Initializes the tree by:
     * 1. Building a map of nodes by ID
     * 2. Resolving parent-child relationships
     * 3. Computing tree dimensions
     * 4. Updating all node states
     * </p>
     *
     * @param rawNodes the list of nodes to build the tree from
     */
    public SkillTree(List<Node> rawNodes) {
        this.nodesById = new HashMap<>();

        for (Node node : rawNodes) {
            this.nodesById.put(node.getId(), node);
        }

        this.resolvePrerequisites();
        this.computeDimensions();
        this.updateTree();
    }

    /**
     * Adds one point to the node at the given coordinates when allowed.
     *
     * @param coords coordinates of the node in the skill tree
     * @return {@code true} if the node was leveled up, otherwise {@code false}
     */
    public boolean addPoint(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        if (node == null) {
            return false;
        }

        NodeType state = node.getState();
        if (state != NodeType.ACCESSIBLE && state != NodeType.ACTIVE) {
            return false;
        }

        if (node.getCurrentLevel() >= node.getMaxLevel()) {
            return false;
        }

        node.levelUp();
        updateTree();
        return true;
    }

    /**
     * Removes one point from the node at the given coordinates when allowed.
     *
     * @param coords coordinates of the node in the skill tree
     * @return {@code true} if the node was leveled down, otherwise {@code false}
     */
    public boolean removePoint(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        if (node == null || node.getState() != NodeType.ACTIVE || node.getCurrentLevel() <= 0 || node.getCost() == 0) {
            return false;
        }

        node.levelDown();
        updateTree();
        return true;
    }

    /**
     * Computes the bounding box dimensions of all nodes in the tree.
     * <p>
     * Calculates the minimum coordinates and dimensions (width/height) that
     * encompass all nodes in the skill tree. Used for rendering and layout purposes.
     * </p>
     */
    private void computeDimensions() {
        if (nodesById.isEmpty()) {
            resetDimensions();
            return;
        }

        int[] bounds = calculateBounds();
        if (bounds.length > 0) {
            applyBounds(bounds);
        } else {
            resetDimensions();
        }
    }

    /**
     * Resets all dimension values to zero.
     * <p>
     * Called when the tree is empty or has no nodes with coordinates.
     * </p>
     */
    private void resetDimensions() {
        this.minX = 0;
        this.minY = 0;
        this.width = 0;
        this.height = 0;
    }

    /**
     * Applies the calculated bounds to the tree's dimension fields.
     *
     * @param bounds array containing [minX, minY, width, height]
     */
    private void applyBounds(int[] bounds) {
        this.minX = bounds[0];
        this.minY = bounds[1];
        this.width = bounds[2];
        this.height = bounds[3];
    }

    /**
     * Calculates the bounding box of all nodes with coordinates.
     * <p>
     * Computes the minimum and maximum X/Y coordinates of all nodes,
     * then calculates the overall width and height.
     * </p>
     *
     * @return array containing [minX, minY, width, height], or empty array if no nodes have coordinates
     */
    private int[] calculateBounds() {
        List<Coordinates> allCoords = nodesById.values().stream()
                .map(Node::getCoordinates)
                .filter(Objects::nonNull)
                .toList();

        if (!allCoords.isEmpty()) {
            int currentMinX = allCoords.stream().mapToInt(Coordinates::getX).min().orElse(0);
            int currentMaxX = allCoords.stream().mapToInt(Coordinates::getX).max().orElse(0);
            int currentMinY = allCoords.stream().mapToInt(Coordinates::getY).min().orElse(0);
            int currentMaxY = allCoords.stream().mapToInt(Coordinates::getY).max().orElse(0);
            return new int[]{
                    currentMinX,
                    currentMinY,
                    currentMaxX - currentMinX + 1,
                    currentMaxY - currentMinY + 1
            };
        } else {
            return new int[]{};
        }
    }

    /**
     * Traverses the tree to update the states of all nodes based on their prerequisites.
     * <p>
     * Repeatedly iterates through all nodes, updating their states based on whether
     * their parents are unlocked. Continues until no state changes occur (convergence).
     * This ensures all nodes reach their correct accessibility state.
     * </p>
     */
    public void updateTree() {
        boolean changed;
        do {
            changed = false;
            for (Node node : nodesById.values()) {
                if (updateNodeState(node)) {
                    changed = true;
                }
            }
        } while (changed);
    }

    /**
     * Updates a single node's state based on its parent nodes' unlock status.
     * <p>
     * If the node has at least one unlocked parent (or no parents), it becomes accessible.
     * If it has no unlocked parents, it becomes inactive or deactivates if previously unlocked.
     * </p>
     *
     * @param node the node to update
     * @return {@code true} if the node's state changed, {@code false} otherwise
     */
    private boolean updateNodeState(Node node) {
        boolean hasActiveParent = isHasActiveParent(node);

        if (hasActiveParent) {
            if (!node.isUnlocked() && node.getState() != NodeType.ACCESSIBLE) {
                node.makeAccessible();
                return true;
            }
        } else {
            if (node.isUnlocked()) {
                node.deactivate();
                return true;
            } else if (node.getState() != NodeType.INACTIVE) {
                node.makeInactive();
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if a node has at least one unlocked parent node.
     * <p>
     * A node with no parents is considered to have an "active parent" (root node).
     * A node with parents is checked to see if any of them are currently unlocked.
     * </p>
     *
     * @param node the node to check
     * @return {@code true} if the node has an active parent or is a root node, {@code false} otherwise
     */
    private boolean isHasActiveParent(Node node) {
        boolean hasActiveParent = false;

        if (node.getParents().isEmpty()) {
            hasActiveParent = true;
        } else {
            for (Node parent : node.getParents()) {
                if (parent.isUnlocked()) {
                    hasActiveParent = true;
                    break;
                }
            }
        }
        return hasActiveParent;
    }

    /**
     * Connects nodes together based on their prerequisites and identifies the root node.
     * <p>
     * Processes all nodes to establish parent-child relationships by linking nodes
     * to their prerequisite nodes. Also identifies and sets the root node.
     * </p>
     */
    private void resolvePrerequisites() {
        for (Node node : nodesById.values()) {
            List<String> prerequisiteIds = node.getPrerequisiteIds();

            if (prerequisiteIds == null || prerequisiteIds.isEmpty()) {
                setAsRootIfMatching(node);
            } else {
                connectNodeToParents(node, prerequisiteIds);
            }
        }
    }

    /**
     * Sets the node as the root of the tree if it matches the configured root node ID.
     * <p>
     * Only sets the root if no root has been previously set. Used during tree initialization.
     * </p>
     *
     * @param node the node to consider as a potential root
     */
    private void setAsRootIfMatching(Node node) {
        if (this.root == null && Objects.equals(node.getId(), SKILLTREE_ROOT_NODE_ID)) {
            this.root = node;
        }
    }

    /**
     * Connects a node to all its parent nodes specified by their IDs.
     * <p>
     * Creates bidirectional parent-child relationships: the node adds parents
     * to its parent list, and each parent adds this node as a child.
     * </p>
     *
     * @param node      the node to connect
     * @param parentIds the IDs of the parent nodes
     */
    private void connectNodeToParents(Node node, List<String> parentIds) {
        for (String parentId : parentIds) {
            Node parent = nodesById.get(parentId);
            if (parent != null) {
                node.addParent(parent);
                parent.addChild(node);
            }
        }
    }

    /**
     * Retrieves the current skill level of the node at the given coordinates.
     *
     * @param coords the coordinates of the target node
     * @return the current level of the node, or 0 if no node exists at those coordinates
     */
    public int getCurrentLevel(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getCurrentLevel() : 0;
    }

    /**
     * Retrieves the maximum skill level of the node at the given coordinates.
     *
     * @param coords the coordinates of the target node
     * @return the maximum level of the node, or 0 if no node exists at those coordinates
     */
    public int getMaxLevel(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getMaxLevel() : 0;
    }

    /**
     * Retrieves the cost (in skill points) of the node at the given coordinates.
     *
     * @param coords the coordinates of the target node
     * @return the cost of the node, or 0 if no node exists at those coordinates
     */
    public int getCost(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getCost() : 0;
    }

    /**
     * Calculates the total number of skill points spent on the tree.
     * <p>
     * Returns the sum of (currentLevel × cost) for each non-root node.
     * The root node is excluded from this calculation.
     * </p>
     *
     * @return the total skill points spent
     */
    public int getUsedPoints() {
        int used = 0;
        for (Node node : nodesById.values()) {
            if (node == root) {
                continue;
            }
            used += node.getCurrentLevel() * node.getCost();
        }
        return used;
    }

    /**
     * Retrieves a node by its unique ID.
     *
     * @param id the unique identifier of the node
     * @return the node with the given ID, or {@code null} if not found
     */
    public Node getNodeById(String id) {
        return nodesById.get(id);
    }

    /**
     * Retrieves the node at the given coordinates in the skill tree grid.
     * <p>
     * Performs a linear search through all nodes to find one matching the given coordinates.
     * </p>
     *
     * @param coords the coordinates to search for
     * @return the node at those coordinates, or {@code null} if no node exists there
     */
    public Node getNodeByCoordinates(Coordinates coords) {
        if (coords == null) return null;
        for (Node node : nodesById.values()) {
            if (node.getCoordinates() != null &&
                    node.getCoordinates().getX() == coords.getX() &&
                    node.getCoordinates().getY() == coords.getY()) {
                return node;
            }
        }
        return null;
    }

    /**
     * Retrieves all parent coordinates for the node at the given coordinates.
     *
     * @param coords coordinates of the target node
     * @return a stream of parent coordinates, or an empty stream if the node does not exist
     */
    public Stream<Coordinates> getNodeParentCoordinates(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        if (node == null) {
            return Stream.empty();
        }

        return node.getParents().stream()
                .map(Node::getCoordinates)
                .filter(Objects::nonNull);
    }

    /**
     * Checks if a node exists at the given coordinates.
     *
     * @param coords the coordinates to check
     * @return {@code true} if a node exists at those coordinates, {@code false} otherwise
     */
    public boolean hasNodeAt(Coordinates coords) {
        return getNodeByCoordinates(coords) != null;
    }

    /**
     * Retrieves the name of the node at the given coordinates.
     *
     * @param coords coordinates of the node in the skill tree
     * @return the node name if found, otherwise {@code null}
     */
    public String getNodeName(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getName() : null;
    }

    /**
     * Retrieves the description of the node at the given coordinates.
     *
     * @param coords coordinates of the node in the skill tree
     * @return the node description if found, otherwise {@code null}
     */
    public String getNodeDescription(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getCompleteNodeDescription() : null;
    }

    /**
     * Retrieves the current state of the node at the given coordinates.
     *
     * @param coords coordinates of the node in the skill tree
     * @return the node state at those coordinates, or {@link NodeType#EMPTY} if no node exists
     */
    public NodeType getNodeType(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getState() : NodeType.EMPTY;
    }

    /**
     * Retrieves all nodes in the skill tree.
     *
     * @return a collection of all nodes
     */
    public Collection<Node> getAllNodes() {
        return nodesById.values();
    }

    /**
     * Retrieves the root node of the skill tree.
     *
     * @return the root node, or {@code null} if no root has been set
     */
    public Node getRoot() {
        return root;
    }

    /**
     * Retrieves the minimum X coordinate of any node in the tree.
     *
     * @return the minimum X coordinate
     */
    public int getMinX() {
        return minX;
    }

    /**
     * Retrieves the minimum Y coordinate of any node in the tree.
     *
     * @return the minimum Y coordinate
     */
    public int getMinY() {
        return minY;
    }

    /**
     * Retrieves the width of the bounding box containing all nodes.
     *
     * @return the tree width
     */
    public int getTreeWidth() {
        return width;
    }

    /**
     * Retrieves the height of the bounding box containing all nodes.
     *
     * @return the tree height
     */
    public int getTreeHeight() {
        return height;
    }
}
