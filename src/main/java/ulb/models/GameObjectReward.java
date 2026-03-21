package ulb.models;

import javafx.scene.image.Image;
import ulb.App;
import ulb.PlayerState;
import ulb.config.Config;
import ulb.controllers.IMetaController;
import ulb.controllers.MetaController;
import ulb.models.parsers.GameObjectParser;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class GameObjectReward extends Reward {
    final IMetaController metaController;
    GameObject object;

    public GameObjectReward(IMetaController metaController, GameObject object) {
        this.metaController = metaController;
        this.object = object;
    }

    public static Reward getRandom(IMetaController metaController) {
        // this is what java wants me to do
        // FIXME: Consider caching the parsed full item list Somewhere at least
        List<GameObject> itemList = new java.util.ArrayList<>(
                GameObjectParser.parseGameObjects(
                                Objects.requireNonNull(
                                        GameObjectReward.class.getResource(Config.OBJECT_LIST_PATH)))
                        .values()
                        .stream()
                        .toList()
        );
        Collections.shuffle(itemList);
        return new GameObjectReward(metaController, itemList.getFirst());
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

    @Override
    public void applyReward(PlayerState state) throws Exception {
        state.getInventory().addGameObject(object);
        metaController.nextStep();
    }
}
