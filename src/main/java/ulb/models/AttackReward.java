package ulb.models;

import javafx.scene.image.Image;
import ulb.PlayerState;
import ulb.controllers.IMetaController;
import ulb.controllers.MetaController;
import ulb.controllers.reward.BugemonRewardScreenController;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.parsers.AttackParser;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import static ulb.config.Config.ATTACKS_JSON_PATH;
import static ulb.config.Config.BOULDAX_SPRITE_PATH;

public class AttackReward extends TargetedReward {
    Attack attack;
    private int indexToReplace = -1;

    public AttackReward(IMetaController metaController, BugemonRewardScreenController bugemonRewardScreenController, Attack attack) {
        super(metaController, bugemonRewardScreenController);
        this.attack = attack;
    }

    public static Reward getRandom(IMetaController metaController, BugemonRewardScreenController bugemonRewardScreenController) {
        List<Attack> allAttacks = AttackParser.parseAttacks(Objects.requireNonNull(AttackReward.class.getResource(ATTACKS_JSON_PATH)));
        Random random = new Random();
        Attack randomAttack = allAttacks.get(random.nextInt(allAttacks.size()));
        return new AttackReward(metaController, bugemonRewardScreenController, randomAttack);
    }

    public void setIndexToReplace(int index) {
        this.indexToReplace = index;
    }

    @Override
    public void apply(Bugemon bugemon) {
        if (indexToReplace != -1) {
            bugemon.replaceAttack(indexToReplace, attack);
        } else {
            System.out.println("Index to replace not set in AttackReward");
        }
    }

    @Override
    public String getName() {
        return "Nouvelle attaque: " + attack.getName();
    }

    @Override
    public String getDesc() {
        return "Apprend '" + attack.getName() + "' a un Bugemon de votre choix. C'est une attaque type " + attack.getType() + " de puissance " + attack.getPower();
    }

    @Override
    public Image getImage() {
        try {
            return new Image(Objects.requireNonNull(getClass().getResource(BOULDAX_SPRITE_PATH)).openStream()); // Placeholder given we do not have actual images for moves
        } catch (IOException e) {
            e.printStackTrace();
            return null; // swagever
        }
    }

    public Attack getAttack() {
        return attack;
    }
}
