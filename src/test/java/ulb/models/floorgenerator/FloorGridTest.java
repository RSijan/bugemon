package ulb.models.floorgenerator;

import org.junit.Test;
import ulb.utils.Coordinates;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;


public class FloorGridTest {

    public final static int HEIGHT = 5;
    public final static int WIDTH = 5;


    private int getSize(List<?> grid) {
        return grid.size();
    }

    @Test
    public void testConstructor() {
        FloorGrid grid = new FloorGrid();
        int height = getSize(grid.getInternalGrid());
        int width = getSize(grid.getInternalGrid().getFirst());

        assertEquals("The height of grid must be 5", HEIGHT, height);
        assertEquals("The width of grid must be 5", WIDTH, width);
    }

    @Test
    public void testGenerateFloor() {
        for (int i = 0; i < 1000; i++) {
            FloorGrid grid = new FloorGrid();
            grid.generateFloor();
            assertEquals("Start must be in the middle of the gird on 2 2", 0, grid.getCellBranchNumber(new Coordinates(2, 2)));
            assertTrue("Number of combat rooms must be between 4 and 6", grid.combatRoomCount >= 4 && grid.combatRoomCount <= 6);
            assertTrue("Number of Bonus rooms must be between 2 and 3", grid.bonusRoomCount >= 2 && grid.bonusRoomCount <= 3);
        }
    }

    @Test
    public void testLongestBranchIsCorrect() {
        FloorGrid grid = new FloorGrid();
        grid.generateFloor();

        FloorGridBranch longest = grid.getLongestBranch();

        for (FloorGridBranch branch : grid.getBranches()) {
            assertTrue(longest.getBranchLength() >= branch.getBranchLength());
        }
    }

}
