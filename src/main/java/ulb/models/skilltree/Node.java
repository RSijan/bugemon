package ulb.models.skilltree;

import ulb.skills.Skill;
import ulb.utils.Coordinates;

import java.util.ArrayList;
import java.util.List;

public class Node {
    private List<Node> parents;
    private List<Node> children;
    private List<String> prerequisiteIds;


    private NodeType state;
    private final String id;
    private final String name;
    private final String description;
    private final int cost;
    private final int maxLevel;
    private int currentLevel;
    private boolean isUnlocked;
    private Coordinates coordinates;
    private Skill effect;

    public Node(NodeType state, String id, String name, String description, int cost, int maxLevel, Coordinates coordinates, Skill effect, List<String> prerequisiteIds) {
        this.state = state;
        this.id = id;
        this.name = name;
        this.description = description;
        this.cost = cost;
        this.currentLevel = 1;
        this.maxLevel = maxLevel;
        this.coordinates = coordinates;
        this.effect = effect;
        this.prerequisiteIds = prerequisiteIds;

        this.parents = new ArrayList<>();
        this.children = new ArrayList<>();
        this.isUnlocked = false;
    }

    public void unlockNode() {
        isUnlocked = true;
        state = NodeType.ACCESSIBLE;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getCost() {
        return cost;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public boolean isUnlocked() {
        return isUnlocked;
    }

    public NodeType getState() {
        return state;
    }

    public Skill getEffect() {
        return effect;
    }

    public List<String> getPrerequisiteIds() {
        return prerequisiteIds;
    }
}
