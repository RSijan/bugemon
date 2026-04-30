package ulb.models.skilltree;

import ulb.utils.Coordinates;
import java.util.*;
import java.util.stream.Stream;

/**
 * Manages the runtime state and progression of a player's skill tree.
 */
public class SkillTree {
    private final Map<String, Node> nodesById;
    private final Node root;
    private final SkillTreeDimensions dimensions;

    protected SkillTree(Map<String, Node> nodesById, Node root, SkillTreeDimensions dimensions) {
        this.nodesById = nodesById;
        this.root = root;
        this.dimensions = dimensions;
        this.updateTree();
    }

    /**
     * Levels up a node if it is accessible or already active.
     */
    public boolean addPoint(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        if (node == null || node.getCurrentLevel() >= node.getMaxLevel()) {
            return false;
        }

        NodeType state = node.getState();
        if (state == NodeType.ACCESSIBLE || state == NodeType.ACTIVE) {
            node.levelUp();
            updateTree();
            return true;
        }
        return false;
    }

    /**
     * Levels down a node and updates the tree accessibility.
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
     * Updates the state of all nodes based on their prerequisites until convergence.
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

    private boolean updateNodeState(Node node) {
        boolean hasActiveParent = node.getParents().isEmpty() ||
                node.getParents().stream().anyMatch(Node::isUnlocked);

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
     * Calculates the total skill points spent, excluding the root.
     */
    public int getUsedPoints() {
        return nodesById.values().stream()
                .filter(node -> node != root)
                .mapToInt(node -> node.getCurrentLevel() * node.getCost())
                .sum();
    }

    public Node getNodeByCoordinates(Coordinates coords) {
        if (coords == null) return null;
        return nodesById.values().stream()
                .filter(n -> n.getCoordinates() != null &&
                        n.getCoordinates().getX() == coords.getX() &&
                        n.getCoordinates().getY() == coords.getY())
                .findFirst()
                .orElse(null);
    }

    public Stream<Coordinates> getNodeParentCoordinates(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node == null ? Stream.empty() : node.getParents().stream()
                .map(Node::getCoordinates)
                .filter(Objects::nonNull);
    }

    public Node getNodeById(String id) { return nodesById.get(id); }
    public boolean hasNodeAt(Coordinates coords) { return getNodeByCoordinates(coords) != null; }
    public Collection<Node> getAllNodes() { return nodesById.values(); }
    public Node getRoot() { return root; }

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

    public String getNodeName(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getName() : null;
    }

    public String getNodeDescription(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getCompleteNodeDescription() : null;
    }

    public NodeType getNodeType(Coordinates coords) {
        Node node = getNodeByCoordinates(coords);
        return node != null ? node.getState() : NodeType.EMPTY;
    }

    public int getMinX() { return dimensions.getMinX(); }
    public int getMinY() { return dimensions.getMinY(); }
    public int getTreeWidth() { return dimensions.getWidth(); }
    public int getTreeHeight() { return dimensions.getHeight(); }
}