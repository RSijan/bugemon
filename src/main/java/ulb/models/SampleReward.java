package ulb.models;

import javafx.scene.image.Image;

public class SampleReward implements Reward {

    private final String name;
    private final String desc;
    private final Image image;

    public SampleReward(String name, String desc, Image image){
        this.name = name;
        this.desc = desc;
        this.image = image;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDesc() {
        return desc;
    }

    @Override
    public Image getImage() {
        return image;
    }

    @Override
    public void applyReward() {
        System.out.println("Reward Obtained.");
    }
}
