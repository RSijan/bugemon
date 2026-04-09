package ulb.models.skilltree;

import ulb.utils.Coordinates;

import java.util.ArrayList;
import java.util.List;

public class Node {
    private List<Node> parents;
    private List<Node> children;
    private final ArrayList<Node> prerequisites;

    private NodeType state;
    private final String id;
    private final String name;
    private final String description;
    private final int cost;
    private final int maxLevel;
    private int currentLevel;
    private boolean isUnlocked;
    private Coordinates coordinates;

    public Node(NodeType state, String id, String name, String description, int cost, int maxLevel, Coordinates coordinates) {
        this.state = state;
        this.id = id;
        this.name = name;
        this.description = description;
        this.cost = cost;
        this.currentLevel = 1;
        this.maxLevel = maxLevel;
        this.coordinates = coordinates;

        this.parents = new ArrayList<>();
        this.children = new ArrayList<>();
        this.prerequisites = new ArrayList<Node>();
        this.isUnlocked = false;
    }

    public void unlockNode() {
        isUnlocked = true;
        state = NodeType.ACCESSIBLE;
    }

}
