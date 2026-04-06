package ulb.models;

import javafx.scene.image.Image;

import java.io.IOException;

/**
 * Represents a generic reward that can be granted to a player.
 * This class serves as a base for various types of rewards (items, attacks, etc..).
 */
public abstract class Reward {

    public abstract String getName();
    public abstract String getDesc();

    public abstract Image getImage() throws IOException;
}
