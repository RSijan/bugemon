package ulb.models.skilltree;

import com.google.inject.Singleton;
import ulb.config.Config;

import java.util.*;

/**
 * Service responsible for constructing the SkillTree structure.
 * Now a non-static singleton to be managed by Dependency Injection.
 */
@Singleton
public class SkillTreeBuilder {

    /**
     * Builds a fully initialized SkillTree from a list of nodes.
     *
     * @param rawNodes the list of nodes to process
     * @return a configured SkillTree instance
     */
    public SkillTree build(List<Node> rawNodes) {
        Map<String, Node> nodesById = new HashMap<>();
        for (Node node : rawNodes) {
            nodesById.put(node.getId(), node);
        }

        Node root = resolvePrerequisites(nodesById);
        SkillTreeDimensions dimensions = new SkillTreeDimensions(nodesById.values());

        return new SkillTree(nodesById, root, dimensions);
    }

    private Node resolvePrerequisites(Map<String, Node> nodesById) {
        Node root = null;
        for (Node node : nodesById.values()) {
            List<String> prerequisiteIds = node.getPrerequisiteIds();

            if (prerequisiteIds == null || prerequisiteIds.isEmpty()) {
                if (root == null && Objects.equals(node.getId(), Config.SKILLTREE_ROOT_NODE_ID)) {
                    root = node;
                }
            } else {
                connectToParents(node, prerequisiteIds, nodesById);
            }
        }
        return root;
    }

    private void connectToParents(Node node, List<String> parentIds, Map<String, Node> nodesById) {
        for (String parentId : parentIds) {
            Node parent = nodesById.get(parentId);
            if (parent != null) {
                node.addParent(parent);
                parent.addChild(node);
            }
        }
    }
}