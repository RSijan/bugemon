package ulb.models.skilltree;

import org.junit.Before;
import org.junit.Test;
import ulb.utils.Coordinates;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class SkillTreeTest {

    private SkillTreeBuilder skillTreeBuilder;
    private Node rootNode;
    private Node childNode1;
    private Node childNode2;
    private Node leafNode;

    @Before
    public void setUp() {
        skillTreeBuilder = new SkillTreeBuilder();

        rootNode = new Node.Builder("start", "Root")
                .state(NodeType.INACTIVE)
                .description("Root desc")
                .cost(0)
                .maxLevel(1)
                .coordinates(new Coordinates(0, 0))
                .build();
        childNode1 = new Node.Builder("child1", "Child 1")
                .state(NodeType.INACTIVE)
                .description("Child 1 desc")
                .cost(1)
                .maxLevel(1)
                .coordinates(new Coordinates(-1, 1))
                .prerequisiteIds(List.of("start"))
                .build();
        childNode2 = new Node.Builder("child2", "Child 2")
                .state(NodeType.INACTIVE)
                .description("Child 2 desc")
                .cost(1)
                .maxLevel(1)
                .coordinates(new Coordinates(1, 1))
                .prerequisiteIds(List.of("start"))
                .build();
        leafNode = new Node.Builder("leaf", "Leaf")
                .state(NodeType.INACTIVE)
                .description("Leaf desc")
                .cost(1)
                .maxLevel(1)
                .coordinates(new Coordinates(0, 2))
                .prerequisiteIds(List.of("child1", "child2"))
                .build();
    }

    @Test
    public void testTreeInitializationAndPrerequisites() {
        List<Node> rawNodes = Arrays.asList(rootNode, childNode1, childNode2, leafNode);

        SkillTree skillTree = skillTreeBuilder.build(rawNodes);

        assertEquals("The tree should automatically detect the root node", rootNode, skillTree.getRoot());

        assertEquals("Root should have 2 children", 2, rootNode.getChildren().size());
        assertTrue("Root should contain child1", rootNode.getChildren().contains(childNode1));
        assertTrue("Root should contain child2", rootNode.getChildren().contains(childNode2));

        assertEquals("Child1 should have 1 parent", 1, childNode1.getParents().size());
        assertEquals("Child1's parent should be root", rootNode, childNode1.getParents().getFirst());

        assertEquals("Leaf should have 2 parents", 2, leafNode.getParents().size());
        assertTrue("Leaf should have child1 as parent", leafNode.getParents().contains(childNode1));
        assertTrue("Leaf should have child2 as parent", leafNode.getParents().contains(childNode2));

        // check node retrieval by ID
        assertEquals("Retrieving node by ID should return the correct instance", childNode1, skillTree.getNodeById("child1"));
        assertNull("Retrieving an invalid ID should return null", skillTree.getNodeById("invalid_id"));
    }

    @Test
    public void testUpdateTreeLogic() {
        List<Node> rawNodes = Arrays.asList(rootNode, childNode1, childNode2, leafNode);

        SkillTree skillTree = skillTreeBuilder.build(rawNodes);

        // to simulate purchasing the root node.
        rootNode.unlockNode();

        // children should become ACCESSIBLE
        skillTree.updateTree();

        assertEquals("Root should be ACTIVE", NodeType.ACTIVE, rootNode.getState());
        assertEquals("Child1 should now be ACCESSIBLE", NodeType.ACCESSIBLE, childNode1.getState());
        assertEquals("Child2 should now be ACCESSIBLE", NodeType.ACCESSIBLE, childNode2.getState());
        assertEquals("Leaf should still be INACTIVE", NodeType.INACTIVE, leafNode.getState());

        childNode1.unlockNode();
        skillTree.updateTree();

        assertEquals("Leaf should now be ACCESSIBLE with one active parent", NodeType.ACCESSIBLE, leafNode.getState());

        leafNode.unlockNode();
        skillTree.updateTree();
        assertEquals("Leaf should be ACTIVE", NodeType.ACTIVE, leafNode.getState());

        // deactivation
        childNode1.levelDown();
        skillTree.updateTree();

        assertEquals("Child1 should revert to ACCESSIBLE", NodeType.ACCESSIBLE, childNode1.getState());
        assertEquals("Leaf should cascade deactivate to INACTIVE", NodeType.INACTIVE, leafNode.getState());
        assertFalse("Leaf should no longer be unlocked", leafNode.isUnlocked());
        assertEquals("Leaf level should be 0", 0, leafNode.getCurrentLevel());
    }

    @Test
    public void testTreeDimensionsAndOffsets() {
        List<Node> rawNodes = Arrays.asList(rootNode, childNode1, childNode2, leafNode);

        SkillTree skillTree = skillTreeBuilder.build(rawNodes);

        assertEquals("Minimum X coordinate should be -1", -1, skillTree.getMinX());
        assertEquals("Tree width should be 3", 3, skillTree.getTreeWidth());

        assertEquals("Minimum Y coordinate should be 0", 0, skillTree.getMinY());
        assertEquals("Tree height should be 3", 3, skillTree.getTreeHeight());
    }
}