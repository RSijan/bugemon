package ulb.models.reward;

import javafx.scene.image.Image;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Represents a generic reward that can be granted to a player.
 * This class serves as a base for various types of rewards (items, attacks, etc..).
 */
public abstract class Reward {

    public abstract String getName();
    public abstract String getDesc();

    public abstract @Nullable Image getImage();
}
