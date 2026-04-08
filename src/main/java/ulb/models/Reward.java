package ulb.models;

import javafx.scene.image.Image;
import org.checkerframework.checker.nullness.qual.Nullable;

public abstract class Reward {
    public abstract String getName();

    public abstract String getDesc();

    public abstract @Nullable Image getImage();
}
