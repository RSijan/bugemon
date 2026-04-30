package ulb.models.floorgenerator;

import org.junit.Test;
import ulb.models.tower.RoomType;
import ulb.utils.Coordinates;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class FloorGridTest {

    private int getSize(List<?> grid) {
        return grid.size();
    }

    /**
     * Helper method to count the number of rooms of a specific type in the grid.
     */
    private int countRooms(FloorGrid grid, RoomType type) {
        int count = 0;
        for (List<FloorGridCell> row : grid.getInternalGrid()) {
            for (FloorGridCell cell : row) {
                if (cell.getRoomType() == type) {
                    count++;
                }
            }
        }
        return count;
    }

    @Test
    public void testConstructor() {
        // Updated to pass dimensions from the generator's constants
        FloorGrid grid = new FloorGrid(FloorGenerator.WIDTH, FloorGenerator.HEIGHT);

        int height = getSize(grid.getInternalGrid());
        int width = getSize(grid.getInternalGrid().getFirst());

        assertEquals("The height of grid must be 5", FloorGenerator.HEIGHT, height);
        assertEquals("The width of grid must be 5", FloorGenerator.WIDTH, width);
    }

    @Test
    public void testGenerateFloor() {
        FloorGenerator generator = new FloorGenerator();

        for (int i = 0; i < 1000; i++) {
            FloorGrid grid = generator.generateFloor();

            // Check if the start room is placed correctly
            Coordinates startCoords = FloorGenerator.START_ROOM_COORDINATES;
            assertEquals("Start must be in the middle of the grid", 0, grid.getCellBranchNumber(startCoords));
            assertEquals("Center cell must be of type START", RoomType.START, grid.getCell(startCoords).getRoomType());

            // Count the rooms manually to verify the generator's constraints
            int combatCount = countRooms(grid, RoomType.COMBAT);
            int bonusCount = countRooms(grid, RoomType.REWARD);

            assertTrue("Number of combat rooms must be between " + FloorGenerator.MIN_COMBAT_ROOM_COUNT + " and " + FloorGenerator.MAX_COMBAT_ROOM_COUNT,
                    combatCount >= FloorGenerator.MIN_COMBAT_ROOM_COUNT && combatCount <= FloorGenerator.MAX_COMBAT_ROOM_COUNT);

            assertTrue("Number of Bonus rooms must be between " + FloorGenerator.MIN_BONUS_ROOM_COUNT + " and " + FloorGenerator.MAX_BONUS_ROOM_COUNT,
                    bonusCount >= FloorGenerator.MIN_BONUS_ROOM_COUNT && bonusCount <= FloorGenerator.MAX_BONUS_ROOM_COUNT);
        }
    }

    @Test
    public void testBossRoomIsOnLongestBranch() {
        FloorGenerator generator = new FloorGenerator();
        FloorGrid grid = generator.generateFloor();

        // Find the longest branch manually from the generated grid
        FloorGridBranch longest = grid.getBranches().getFirst();
        for (FloorGridBranch branch : grid.getBranches()) {
            if (branch.getBranchLength() > longest.getBranchLength()) {
                longest = branch;
            }
        }

        // The real business logic to test: The boss is placed at the end of the longest branch
        assertEquals("The last cell of the longest branch must be the BOSS room",
                RoomType.BOSS, longest.getLastCell().getRoomType());
    }
}