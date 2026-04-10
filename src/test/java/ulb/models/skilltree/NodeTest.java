package ulb.models.skilltree;

import org.junit.Before;
import org.junit.Test;
import ulb.utils.Coordinates;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class NodeTest {

    private Node inactiveNode;
    private Node startingNode;

    @Before
    public void setUp() {
        // Initialize nodes for each test
        inactiveNode = new Node(NodeType.INACTIVE, "test_1", "Test Node", "A test node", 1, 3, new Coordinates(0, 1), null, new ArrayList<>());
        startingNode = new Node(NodeType.ACCESSIBLE, "start", "Start Node", "The starting node", 0, 1, new Coordinates(0, 0), null, new ArrayList<>());
    }

    @Test
    public void testInitialState() {
        assertEquals("An inactive node should have INACTIVE state", NodeType.INACTIVE, inactiveNode.getState());
        assertEquals("An inactive node should start at level 0", 0, inactiveNode.getCurrentLevel());
        assertFalse("An inactive node should not be unlocked", inactiveNode.isUnlocked());

        assertEquals("An accessible node should have ACCESSIBLE state", NodeType.ACCESSIBLE, startingNode.getState());
        assertEquals("An accessible node should start at level 0", 0, startingNode.getCurrentLevel());
        assertFalse("An accessible node should not be unlocked", startingNode.isUnlocked());
    }

    @Test
    public void testMakeAccessible() {
        inactiveNode.makeAccessible();
        
        assertEquals("The state should now be ACCESSIBLE", NodeType.ACCESSIBLE, inactiveNode.getState());
        assertEquals("Making a node accessible should not level it up", 0, inactiveNode.getCurrentLevel());
        assertFalse("Making a node accessible should not unlock it", inactiveNode.isUnlocked());

        inactiveNode.makeAccessible();
        assertEquals("The state should remain ACCESSIBLE", NodeType.ACCESSIBLE, inactiveNode.getState());
    }

    @Test
    public void testUnlockNode() {
        inactiveNode.unlockNode();
        
        assertEquals("The state should now be ACTIVE", NodeType.ACTIVE, inactiveNode.getState());
        assertEquals("Unlocking a level 0 node should set its level to 1", 1, inactiveNode.getCurrentLevel());
        assertTrue("The node should be marked as unlocked", inactiveNode.isUnlocked());
    }

    @Test
    public void testLevelUp() {
        inactiveNode.levelUp();
        assertEquals("Level should increment to 1", 1, inactiveNode.getCurrentLevel());
        assertEquals("Leveling up from 0 should activate the node", NodeType.ACTIVE, inactiveNode.getState());
        assertTrue("Leveling up from 0 should unlock the node", inactiveNode.isUnlocked());

        inactiveNode.levelUp();
        assertEquals("Level should increment to 2", 2, inactiveNode.getCurrentLevel());

        inactiveNode.levelUp();
        assertEquals("Level should increment to 3", 3, inactiveNode.getCurrentLevel());

        // attempting to exceed max level
        inactiveNode.levelUp();
        assertEquals("Level should not exceed max level of 3", 3, inactiveNode.getCurrentLevel());
    }

    @Test
    public void testLevelDown() {
        inactiveNode.levelUp();
        assertEquals(1, inactiveNode.getCurrentLevel());

        inactiveNode.levelDown();
        assertEquals("Level should decrement to 0", 0, inactiveNode.getCurrentLevel());
        assertFalse("Leveling down to 0 should lock the node", inactiveNode.isUnlocked());
        assertEquals("Leveling down to 0 should set state to ACCESSIBLE", NodeType.ACCESSIBLE, inactiveNode.getState());

        inactiveNode.levelDown();
        assertEquals("Level should not go below 0", 0, inactiveNode.getCurrentLevel());
    }

    @Test
    public void testMakeInactive() {
        startingNode.makeInactive();
        assertEquals("An accessible node should become inactive", NodeType.INACTIVE, startingNode.getState());
        
        startingNode.makeInactive();
        assertEquals("Making an already inactive node inactive should not change state", NodeType.INACTIVE, startingNode.getState());
    }

    @Test
    public void testDeactivate() {
        inactiveNode.unlockNode();
        assertTrue(inactiveNode.isUnlocked());

        inactiveNode.deactivate();
        
        assertEquals("State should be forced to INACTIVE", NodeType.INACTIVE, inactiveNode.getState());
        assertFalse("Node should be forced to locked", inactiveNode.isUnlocked());
        assertEquals("Level should be forced to 0", 0, inactiveNode.getCurrentLevel());
    }

    @Test
    public void testParentChildRelationships() {
        inactiveNode.addParent(startingNode);
        startingNode.addChild(inactiveNode);

        assertEquals("Inactive node should have exactly 1 parent", 1, inactiveNode.getParents().size());
        assertEquals("The parent should be the starting node", startingNode, inactiveNode.getParents().get(0));

        assertEquals("Starting node should have exactly 1 child", 1, startingNode.getChildren().size());
        assertEquals("The child should be the inactive node", inactiveNode, startingNode.getChildren().get(0));

        // should not add the same parent twice
        inactiveNode.addParent(startingNode);
        assertEquals("Adding the same parent twice should be prevented", 1, inactiveNode.getParents().size());
    }
}