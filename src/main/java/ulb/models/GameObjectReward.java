package ulb.models;

import javafx.scene.image.Image;
import ulb.config.Config;
import ulb.repositories.GameObjectRepository;
import ulb.services.GameObjectService;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class GameObjectReward extends Reward {
    private static final GameObjectService gameObjectService = new GameObjectService(new GameObjectRepository());
    final GameObject object;

    public GameObjectReward(GameObject object) {
        this.object = object;
    }

    public static Reward getRandom() {
        // this is what java wants me to do
        // FIXME: Consider caching the parsed full item list Somewhere at least
        List<GameObject> itemList = new java.util.ArrayList<>(
                gameObjectService.getAllGameObjects(
                                Objects.requireNonNull(
                                        GameObjectReward.class.getResource(Config.OBJECT_LIST_PATH)))
                        .values()
                        .stream()
                        .toList()
        );
        Collections.shuffle(itemList);
        return new GameObjectReward(itemList.getFirst());
    }

    @Override
    public String getName() {
        return "Objet : " + object.getName();
    }

    @Override
    public String getDesc() {
        return object.getDescription();
    }

    @Override
    public Image getImage() {
        // allocation in a getter is very funny but a more robust asset management system is work
        return new Image(object.getSpritePath());
    }

    public GameObject getObject() {
        return object;
    }
}
