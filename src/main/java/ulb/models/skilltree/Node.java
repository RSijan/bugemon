package ulb.models.skilltree;

import ulb.models.skills.Skill;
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
        this.maxLevel = maxLevel;
        this.coordinates = coordinates;
        this.effect = effect;
        this.prerequisiteIds = prerequisiteIds;

        this.parents = new ArrayList<>();
        this.children = new ArrayList<>();
        
        if (state == NodeType.ACCESSIBLE || state == NodeType.ACTIVE) {
            this.isUnlocked = (state == NodeType.ACTIVE);
            this.currentLevel = this.isUnlocked ? 1 : 0;
        } else {
            this.isUnlocked = false;
            this.currentLevel = 0;
        }
    }

    public void makeAccessible() {
        if (this.state == NodeType.INACTIVE) {
            this.state = NodeType.ACCESSIBLE;
        }
    }

    public void unlockNode() {
        isUnlocked = true;
        state = NodeType.ACTIVE;
        if (currentLevel == 0) {
            currentLevel = 1;
        }
    }
    
    public void levelUp() {
        if (currentLevel < maxLevel) {
            currentLevel++;
            if (currentLevel == 1) {
                isUnlocked = true;
                state = NodeType.ACTIVE;
            }
        }
    }

    public void levelDown() {
        if (currentLevel > 0) {
            currentLevel--;
            if (currentLevel == 0) {
                isUnlocked = false;
                state = NodeType.ACCESSIBLE;
            }
        }
    }

    public void makeInactive() {
        if (this.state != NodeType.INACTIVE) {
            this.state = NodeType.INACTIVE;
        }
    }

    public void deactivate() {
        this.state = NodeType.INACTIVE;
        this.isUnlocked = false;
        this.currentLevel = 0;
    }

    public int getCurrentLevel() {
        return currentLevel;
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

    public void addParent(Node parent) {
        if (!this.parents.contains(parent)) {
            this.parents.add(parent);
        }
    }

    public void addChild(Node child) {
        if (!this.children.contains(child)) {
            this.children.add(child);
        }
    }

    public List<Node> getParents() {
        return parents;
    }

    public List<Node> getChildren() {
        return children;
    }

}
