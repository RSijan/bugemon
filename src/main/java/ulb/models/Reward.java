package ulb.models;

import javafx.scene.image.Image;
import ulb.PlayerState;

public abstract class Reward {
    public abstract String getName();
    public abstract String getDesc();
    public abstract Image getImage();
    public abstract void applyReward(PlayerState state);
    public void applyReward() {
        applyReward(PlayerState.getInstance());
    }
}
