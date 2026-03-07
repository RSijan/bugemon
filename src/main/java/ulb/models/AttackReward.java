package ulb.models;

import javafx.scene.image.Image;
import ulb.PlayerState;

import java.io.IOException;
import java.util.Objects;

public class AttackReward extends TargetedReward {
    Attack attack;

    @Override
    protected void apply(Bugemon bugemon) {
        // TODO: Select an attack to replace
        bugemon.replaceAttack(0, attack);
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
            return new Image(Objects.requireNonNull(getClass().getResource("/ulb/assets/png/bouldax.png")).openStream()); // Placeholder given we do not have actual images for moves
        } catch (IOException e) {
            e.printStackTrace();
            return null; // swagever
        }
    }
}
