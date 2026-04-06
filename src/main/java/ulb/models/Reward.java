package ulb.models;

import javafx.scene.image.Image;

import java.io.IOException;

public abstract class Reward {
    public abstract String getName();

    public abstract String getDesc();

    public abstract Image getImage() throws IOException;
}
