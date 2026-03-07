package ulb.models;

import javafx.scene.image.Image;

public interface Reward {
    public String getName();
    public String getDesc();
    public Image getImage();
    public void applyReward();
}
