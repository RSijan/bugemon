package ulb.models.tower;

import org.junit.Test;

import java.util.Objects;

import static org.junit.Assert.assertThrows;

// TODO : fix tests plus en accord avec la classe Floor

public class TestFloor {
    @Test
    public void testLastFloor() {
        Floor f = new Floor(10);
        assert(Objects.equals(f.getFloorName(), "Final BOSS"));
        f.completeFloor();
        f.goToNextFloor();
        assert(f.getFloorNumber() == 10);
        assert(Objects.equals(f.getFloorName(), "Final BOSS"));
        assert(f.isCompleted());
        assert(f.getCurrentRoomIndex() == 0);
    }

    @Test
    public void testNextFloor() {
        Floor f = new Floor(2);
        assert(Objects.equals(f.getFloorName(), "NO02"));
        f.completeFloor();
        f.goToNextFloor();
        assert(f.getFloorNumber() == 3);
        assert(Objects.equals(f.getFloorName(), "NO03"));
        assert(!f.isCompleted());
        assert(f.getCurrentRoomIndex() == 0);
        assert(f.getRoom() instanceof StartRoom);

    }

    @Test
    public void testGoToNextFloorUncompleted() {
        Floor f = new Floor(2);
        f.goToNextFloor();
        assert(f.getFloorNumber() == 2);
        assert(Objects.equals(f.getFloorName(), "NO02"));
        assert(!f.isCompleted());
        assert(f.getCurrentRoomIndex() == 0);
    }

    @Test
    public void testConstructorNumber() {
        Floor f = new Floor(5);
        assert(f.getFloorNumber() == 5);
        assert(Objects.equals(f.getFloorName(), "NO05"));
        assert(!f.isCompleted());
        assert(f.getCurrentRoomIndex() == 0);
    }

    @Test
    public void testConstructorWithInvalidFloorNumber() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Floor(11);
        });
    }

    @Test
    public void testConstructorNoNumber() {
        Floor f = new Floor();
        assert(f.getFloorNumber() == 2);
        assert(Objects.equals(f.getFloorName(), "NO02"));
        assert(!f.isCompleted());
        assert(f.getCurrentRoomIndex() == 0);
    }

    @Test
    public void testLinearRooms() {
        Floor f = new Floor();
        assert(f.getRoom() instanceof StartRoom);
        f.goToNextRoom();
        assert(f.getRoom() instanceof CombatRoom);
        f.goToNextRoom();
        assert(f.getRoom() instanceof CompensationRoom);
        f.goToNextRoom();
        assert(f.getRoom() instanceof CombatRoom);
        f.goToNextRoom();
        assert(f.getRoom() instanceof CombatRoom);
        f.goToNextRoom();
        assert(f.getRoom() instanceof CompensationRoom);
        f.goToNextRoom();
        assert(f.getRoom() instanceof BossRoom);
    }

    @Test
    public void testLinearRoomsLastFloor() {
        Floor f = new Floor(10);
        assert(f.getRoom() instanceof StartRoom);
        f.goToNextRoom();
        assert(f.getRoom() instanceof BossRoom);
    }
}
