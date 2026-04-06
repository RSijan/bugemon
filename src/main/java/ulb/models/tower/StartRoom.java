package ulb.models.tower;

/**
 * Represents the starting room of a floor.
 *
 * <p>This room serves as an introduction to the floor and typically displays
 * information such as the floor title before the player begins progression.
 *
 * <p>It does not contain any gameplay interaction (no combat or rewards).
 */
public class StartRoom extends Room {

    /**
     * Executes the room activity.
     *
     * <p>This usually involves displaying the floor title or introduction
     * screen to the player.
     */
    @Override
    public void doRoomActivity() {
        // show Floor title for a couple of seconds or click to skip
    }
}

