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

    private Node(Builder builder) {
        this.state = builder.state;
        this.id = builder.id;
        this.name = builder.name;
        this.description = builder.description;
        this.cost = builder.cost;
        this.maxLevel = builder.maxLevel;
        this.coordinates = builder.coordinates;
        this.effect = builder.effect;
        this.prerequisiteIds = builder.prerequisiteIds;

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

    /**
     * Builder class for constructing Node instances with cleaner API.
     */
    public static class Builder {
        private final String id;
        private final String name;
        private String description = "";
        private NodeType state = NodeType.INACTIVE;
        private int cost = 0;
        private int maxLevel = 1;
        private Coordinates coordinates;
        private Skill effect;
        private List<String> prerequisiteIds = new ArrayList<>();

        public Builder(String id, String name) {
            this.id = id;
            this.name = name;
        }

        public Builder state(NodeType state) {
            this.state = state;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder cost(int cost) {
            this.cost = cost;
            return this;
        }

        public Builder maxLevel(int maxLevel) {
            this.maxLevel = maxLevel;
            return this;
        }

        public Builder coordinates(Coordinates coordinates) {
            this.coordinates = coordinates;
            return this;
        }

        public Builder effect(Skill effect) {
            this.effect = effect;
            return this;
        }

        public Builder prerequisiteIds(List<String> prerequisiteIds) {
            this.prerequisiteIds = prerequisiteIds;
            return this;
        }

        public Node build() {
            return new Node(this);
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

    public String getCompleteNodeDescription() {
        return "Coût : " + cost + "\n" + description;
    }

    public String getDescription(){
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
