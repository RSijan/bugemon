package ulb.models.skilltree;

import org.junit.Before;
import org.junit.Test;
import ulb.utils.Coordinates;

import java.util.ArrayList;

import org.junit.Assert;

public class NodeTest {

    private Node inactiveNode;
    private Node startingNode;

    @Before
    public void setUp() {
        // Initialize nodes for each test
        inactiveNode = new Node.Builder("test_1", "Test Node")
            .state(NodeType.INACTIVE)
            .description("A test node")
            .cost(1)
            .maxLevel(3)
            .coordinates(new Coordinates(0, 1))
            .prerequisiteIds(new ArrayList<>())
            .build();
        startingNode = new Node.Builder("start", "Start Node")
            .state(NodeType.ACCESSIBLE)
            .description("The starting node")
            .cost(0)
            .maxLevel(1)
            .coordinates(new Coordinates(0, 0))
            .prerequisiteIds(new ArrayList<>())
            .build();
    }

    @Test
    public void testInitialState() {
        Assert.assertEquals("An inactive node should have INACTIVE state", NodeType.INACTIVE, inactiveNode.getState());
        Assert.assertFalse("An inactive node should not be unlocked", inactiveNode.isUnlocked());

        Assert.assertEquals("An accessible node should have ACCESSIBLE state", NodeType.ACCESSIBLE, startingNode.getState());
        Assert.assertEquals("An accessible node should start at level 0", 0, startingNode.getCurrentLevel());
        Assert.assertFalse("An accessible node should not be unlocked", startingNode.isUnlocked());
    }

    @Test
    public void testMakeAccessible() {
        inactiveNode.makeAccessible();
        
        Assert.assertEquals("The state should now be ACCESSIBLE", NodeType.ACCESSIBLE, inactiveNode.getState());
        Assert.assertEquals("Making a node accessible should not level it up", 0, inactiveNode.getCurrentLevel());
        Assert.assertFalse("Making a node accessible should not unlock it", inactiveNode.isUnlocked());

        inactiveNode.makeAccessible();
        Assert.assertEquals("The state should remain ACCESSIBLE", NodeType.ACCESSIBLE, inactiveNode.getState());
    }

    @Test
    public void testUnlockNode() {
        inactiveNode.unlockNode();
        
        Assert.assertEquals("The state should now be ACTIVE", NodeType.ACTIVE, inactiveNode.getState());
        Assert.assertEquals("Unlocking a level 0 node should set its level to 1", 1, inactiveNode.getCurrentLevel());
        Assert.assertTrue("The node should be marked as unlocked", inactiveNode.isUnlocked());
    }

    @Test
    public void testLevelUp() {
        inactiveNode.levelUp();
        Assert.assertEquals("Level should increment to 1", 1, inactiveNode.getCurrentLevel());
        Assert.assertEquals("Leveling up from 0 should activate the node", NodeType.ACTIVE, inactiveNode.getState());
        Assert.assertTrue("Leveling up from 0 should unlock the node", inactiveNode.isUnlocked());

        inactiveNode.levelUp();
        Assert.assertEquals("Level should increment to 2", 2, inactiveNode.getCurrentLevel());

        inactiveNode.levelUp();
        Assert.assertEquals("Level should increment to 3", 3, inactiveNode.getCurrentLevel());

        // attempting to exceed max level
        inactiveNode.levelUp();
        Assert.assertEquals("Level should not exceed max level of 3", 3, inactiveNode.getCurrentLevel());
    }

    @Test
    public void testLevelDown() {
        inactiveNode.levelUp();
        Assert.assertEquals(1, inactiveNode.getCurrentLevel());

        inactiveNode.levelDown();
        Assert.assertEquals("Level should decrement to 0", 0, inactiveNode.getCurrentLevel());
        Assert.assertFalse("Leveling down to 0 should lock the node", inactiveNode.isUnlocked());
        Assert.assertEquals("Leveling down to 0 should set state to ACCESSIBLE", NodeType.ACCESSIBLE, inactiveNode.getState());

        inactiveNode.levelDown();
        Assert.assertEquals("Level should not go below 0", 0, inactiveNode.getCurrentLevel());
    }

    @Test
    public void testMakeInactive() {
        startingNode.makeInactive();
        Assert.assertEquals("An accessible node should become inactive", NodeType.INACTIVE, startingNode.getState());
        
        startingNode.makeInactive();
        Assert.assertEquals("Making an already inactive node inactive should not change state", NodeType.INACTIVE, startingNode.getState());
    }

    @Test
    public void testDeactivate() {
        inactiveNode.unlockNode();
        Assert.assertTrue(inactiveNode.isUnlocked());

        inactiveNode.deactivate();
        
        Assert.assertEquals("State should be forced to INACTIVE", NodeType.INACTIVE, inactiveNode.getState());
        Assert.assertFalse("Node should be forced to locked", inactiveNode.isUnlocked());
        Assert.assertEquals("Level should be forced to 0", 0, inactiveNode.getCurrentLevel());
    }

    @Test
    public void testParentChildRelationships() {
        inactiveNode.addParent(startingNode);
        startingNode.addChild(inactiveNode);

        Assert.assertEquals("Inactive node should have exactly 1 parent", 1, inactiveNode.getParents().size());
        Assert.assertEquals("The parent should be the starting node", startingNode, inactiveNode.getParents().get(0));

        Assert.assertEquals("Starting node should have exactly 1 child", 1, startingNode.getChildren().size());
        Assert.assertEquals("The child should be the inactive node", inactiveNode, startingNode.getChildren().get(0));

        // should not add the same parent twice
        inactiveNode.addParent(startingNode);
        Assert.assertEquals("Adding the same parent twice should be prevented", 1, inactiveNode.getParents().size());
    }
}