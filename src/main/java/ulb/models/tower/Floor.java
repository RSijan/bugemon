package ulb.models.tower;

import com.google.inject.Inject;
import com.google.inject.Injector;

import java.util.ArrayList;

public class Floor {
    final Injector injector;

    private static final int MAX_FLOOR = 10;
    private static final int MIN_FLOOR = 2;
    private static final int LAST_ROOM_INDEX = 6;
    private static final int LAST_ROOM_INDEX_MAX_FLOOR = 1;
    private static final int FIRST_ROOM_INDEX = 0;

    int floorNumber;
    boolean isCompleted;
    boolean isTowerCompleted;
    public int currentRoomIndex;

    ArrayList<Room> rooms = new ArrayList<>();

    private void addRoomsLinear() {
        rooms.add(new StartRoom());
        rooms.add(new CombatRoom());
        rooms.add(injector.getInstance(CompensationRoom.class));
        rooms.add(new CombatRoom());
        rooms.add(new CombatRoom());
        rooms.add(injector.getInstance(CompensationRoom.class));
        rooms.add(new BossRoom());
    }

    private void addRoomsLinearLastFloor() {
        rooms.add(new StartRoom());
        rooms.add(new BossRoom());
    }

    public Floor(Injector injector) {
        this.injector = injector;
        this.floorNumber = MIN_FLOOR;
        this.isCompleted = false;
        this.addRoomsLinear();
        this.currentRoomIndex = FIRST_ROOM_INDEX;
    }

    public Floor(Injector injector, int floorNumber) {
        this.injector = injector;
        if (MIN_FLOOR > floorNumber || floorNumber > MAX_FLOOR) {
            throw new IllegalArgumentException("Floor number must be between 2 and 10");
        }
        this.floorNumber = floorNumber;
        this.isCompleted = false;

        if (floorNumber == MAX_FLOOR) {
            this.addRoomsLinearLastFloor();
        } else {
            this.addRoomsLinear();
        }
        this.currentRoomIndex = FIRST_ROOM_INDEX;
    }

    public void completeFloor() {
        this.isCompleted = true;
    }


    public void goToNextFloor() {
        if (this.floorNumber < MAX_FLOOR && this.isCompleted) {

            this.floorNumber++;
            this.isCompleted = false;
            this.currentRoomIndex = FIRST_ROOM_INDEX;
            this.rooms.clear();                             //is there a way to rewrite new rooms directly?

            if (this.floorNumber == MAX_FLOOR) {
                this.addRoomsLinearLastFloor();
            } else {
                this.addRoomsLinear();
            }
        } else {
            this.isTowerCompleted = true;
        }
    }

    public String getFloorName(){
        if (this.floorNumber == MAX_FLOOR) {
            return "Final BOSS";
        } else {
            return "NO" + "0" + this.floorNumber;
        }
    }

    public int getFloorNumber() {
        return this.floorNumber;
    }

    public boolean isCompleted() {
        return this.isCompleted;
    }

    public boolean isTowerCompleted() {
        return this.isTowerCompleted;
    }

    public Room getRoom() {
        return this.rooms.get(this.currentRoomIndex);
    }

    public int getCurrentRoomIndex() {
        return this.currentRoomIndex;
    }

    public void goToNextRoom() {
        int lastRoomIndex = (this.floorNumber == MAX_FLOOR) ? LAST_ROOM_INDEX_MAX_FLOOR : LAST_ROOM_INDEX;

        if (this.currentRoomIndex < lastRoomIndex) {
            this.currentRoomIndex++;
        } else {
            completeFloor();
            if (this.floorNumber == MAX_FLOOR) {
                this.isTowerCompleted = true;
            }
        }
    }
}
