package ulb.models.tower;

import org.junit.Assert;
import org.junit.Test;
import ulb.models.floorgenerator.Coordinates;

import org.junit.Assert.*;

import static org.junit.Assert.assertTrue;

public class FloorTest {

    @Test
    public void testConstructorWithInvalidFloorNumber() {
        Assert.assertThrows(IllegalArgumentException.class, () -> {
            new Floor(11);
        });

        Assert.assertThrows(IllegalArgumentException.class, () -> {
            new Floor(1);
        });
    }

    @Test
    public void testConstructorNumber() {
        Floor f = new Floor(5);
        Assert.assertEquals(5, f.getFloorNumber());
        Assert.assertEquals("NO05", f.getFloorName());
        Assert.assertFalse(f.isCompleted());
        Assert.assertFalse(f.isTowerCompleted());
    }

    @Test
    public void testConstructorNoNumber() {
        Floor f = new Floor(); // Default : floor number = 2
        Assert.assertEquals(2, f.getFloorNumber());
        Assert.assertEquals("NO02", f.getFloorName());
        Assert.assertFalse(f.isCompleted());
    }

    @Test
    public void testLastFloor() {
        Floor f = new Floor(10); // MAX_FLOOR
        Assert.assertEquals(10, f.getFloorNumber());
        Assert.assertEquals("Final BOSS", f.getFloorName());
        Assert.assertFalse(f.isCompleted());

        f.completeFloor();
        assertTrue(f.isCompleted());
    }

    @Test
    public void testCompleteFloorSetsTowerCompletedOnLastFloor() {
        Floor f = new Floor(10);

        f.completeFloor();

        assertTrue(f.isCompleted());
        assertTrue("Tower should be completed on last floor", f.isTowerCompleted());
    }

    @Test
    public void testGeneratedRoomsContainNonNullRooms() {
        Floor f = new Floor();

        boolean foundRoom = false;

        for (int x = 0; x < 5; x++) {
            for (int y = 0; y < 5; y++) {
                Coordinates c = new Coordinates(x, y);
                if (f.getRoom(c) != null) {
                    foundRoom = true;
                }
            }
        }

        assertTrue("There should be at least one room generated", foundRoom);
    }

    @Test
    public void testGridGenerationHasBranches() {
        Floor f = new Floor();
        Assert.assertNotNull(f.getBranches());
        Assert.assertFalse("Branches should not be empty after generation", f.getBranches().isEmpty());
    }

    @Test
    public void testCoordinateAccess() {
        Floor f = new Floor();
        Coordinates origin = new Coordinates(0, 0);

        try {
            f.getCell(origin);
            f.getRoom(origin);
        } catch (Exception e) {
            Assert.fail("Coordinates access should not raise exception : " + e.getMessage());
        }
    }
}