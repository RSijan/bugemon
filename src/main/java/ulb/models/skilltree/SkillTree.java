package ulb.models.skilltree;

import ulb.utils.Coordinates;

import java.util.*;
import java.util.stream.Stream;

import static ulb.config.Config.SKILLTREE_ROOT_NODE_ID;

public class SkillTree {
    private final Map<String, Node> nodesById;
    private Node root;
    private int minX;
    private int minY;
    private int width;
    private int height;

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
        if (node == null || node.getState() != NodeType.ACTIVE || node.getCurrentLevel() <= 0) {
            return false;
        }

        node.levelDown();
        updateTree();
        return true;
    }

    private void computeDimensions() {
        if (nodesById.isEmpty()) {
            this.minX = 0;
            this.minY = 0;
            this.width = 0;
            this.height = 0;
            return;
        }

        int currentMinX = Integer.MAX_VALUE;
        int currentMaxX = Integer.MIN_VALUE;
        int currentMinY = Integer.MAX_VALUE;
        int currentMaxY = Integer.MIN_VALUE;
        boolean hasCoordinates = false;

        for (Node node : nodesById.values()) {
            if (node.getCoordinates() != null) {
                hasCoordinates = true;
                int x = node.getCoordinates().getX();
                int y = node.getCoordinates().getY();

                if (x < currentMinX) currentMinX = x;
                if (x > currentMaxX) currentMaxX = x;
                if (y < currentMinY) currentMinY = y;
                if (y > currentMaxY) currentMaxY = y;
            }
        }

        if (hasCoordinates) {
            this.minX = currentMinX;
            this.minY = currentMinY;
            this.width = currentMaxX - currentMinX + 1;
            this.height = currentMaxY - currentMinY + 1;
        } else {
            this.minX = 0;
            this.minY = 0;
            this.width = 0;
            this.height = 0;
        }
    }

    /**
     * Traverses the tree to update the states of the nodes
     * based on the ones that have been unlocked.
     */
    public void updateTree() {
        boolean changed;
        do {
            changed = false;
            for (Node node : nodesById.values()) {
                boolean hasActiveParent = isHasActiveParent(node);

                if (hasActiveParent) {
                    if (!node.isUnlocked() && node.getState() != NodeType.ACCESSIBLE) {
                        node.makeAccessible();
                        changed = true;
                    }
                } else {
                    if (node.isUnlocked()) {
                        node.deactivate();
                        changed = true;
                    } else if (node.getState() != NodeType.INACTIVE) {
                        node.makeInactive();
                        changed = true;
                    }
                }
            }
        } while (changed);
    }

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
     * Connects nodes together after parsing the JSON
     * and identifies the root node.
     */
    private void resolvePrerequisites() {
        for (Node node : nodesById.values()) {
            List<String> prerequisiteIds = node.getPrerequisiteIds();

            if (prerequisiteIds == null || prerequisiteIds.isEmpty()) {
                if (this.root == null && Objects.equals(node.getId(), SKILLTREE_ROOT_NODE_ID)) {
                    this.root = node;
                }
            } else {
                for (String parentId : prerequisiteIds) {
                    Node parent = nodesById.get(parentId);
                    if (parent != null) {
                        node.addParent(parent);
                        parent.addChild(node);
                    }
                }
            }
        }
    }

    public int getCurrentLevel(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getCurrentLevel() : 0;
    }

    public int getMaxLevel(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getMaxLevel() : 0;
    }

    public int getCost(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getCost() : 0;
    }

    /**
     * Returns the total number of skill points spent,
     * calculated as the sum of (currentLevel × cost) for each non-root node.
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

    public Node getNodeById(String id) {
        return nodesById.get(id);
    }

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
     * Returns all parent coordinates for the node at the given coordinates.
     *
     * @param coords coordinates of the target node
     * @return stream of parent coordinates, or an empty stream if the node does not exist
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

    public boolean hasNodeAt(Coordinates coords) {
        return getNodeByCoordinates(coords) != null;
    }

    /**
     * Returns the name of the node at the given coordinates.
     *
     * @param coords coordinates of the node in the skill tree
     * @return the node name if found, otherwise {@code null}
     */
    public String getNodeName(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getName() : null;
    }

    /**
     * Returns the description of the node at the given coordinates.
     *
     * @param coords coordinates of the node in the skill tree
     * @return the node description if found, otherwise {@code null}
     */
    public String getNodeDescription(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getDescription() : null;
    }

    /**
     * Returns the current node state at the given coordinates.
     *
     * @param coords coordinates of the node in the skill tree
     * @return node type at those coordinates, or {@link NodeType#EMPTY} if no node exists
     */
    public NodeType getNodeType(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getState() : NodeType.EMPTY;
    }

    public Collection<Node> getAllNodes() {
        return nodesById.values();
    }

    public Node getRoot() {
        return root;
    }

    public int getMinX() {
        return minX;
    }

    public int getMinY() {
        return minY;
    }

    public int getTreeWidth() {
        return width;
    }

    public int getTreeHeight() {
        return height;
    }
}