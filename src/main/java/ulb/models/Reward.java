package ulb.models;

import javafx.scene.image.Image;
import ulb.PlayerState;

public abstract class Reward {
    public abstract String getName();
    public abstract String getDesc();
    public abstract Image getImage();
    public abstract void applyReward(PlayerState state) throws Exception;
    public void applyReward() throws Exception {
        applyReward(PlayerState.getInstance());
    }
}
