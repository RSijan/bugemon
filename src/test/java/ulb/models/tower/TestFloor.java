package ulb.models.tower;

import org.junit.Assert;
import org.junit.Test;
import ulb.models.floorgenerator.Coordinates;

import org.junit.Assert.*;

public class TestFloor {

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
        Assert.assertTrue(f.isCompleted());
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