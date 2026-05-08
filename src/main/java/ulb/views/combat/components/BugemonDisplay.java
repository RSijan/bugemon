package ulb.views.combat.components;

import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import ulb.config.Config;
import ulb.models.Type;
import ulb.models.bugemon.Bugemon;

/**
 * Component responsible for updating the UI elements related to a Bugémon's state
 * (name, HP, sprite, type icon) for a specific side in combat.
 */
public class BugemonDisplay {
    private final Label nameLabel;
    private final ProgressBar hpBar;
    private final Label hpLabel;
    private final ImageView sprite;
    private final ImageView typeIcon;

    /**
     * Initializes the display with the required JavaFX nodes.
     */
    public BugemonDisplay(Label nameLabel, ProgressBar hpBar, Label hpLabel, ImageView sprite, ImageView typeIcon) {
        this.nameLabel = nameLabel;
        this.hpBar = hpBar;
        this.hpLabel = hpLabel;
        this.sprite = sprite;
        this.typeIcon = typeIcon;
    }

    /**
     * Updates the UI fields for an active Bugémon.
     * Displays placeholder values if no Bugémon is active.
     */
    public void update(Bugemon bugemon) {
        if (bugemon != null) {
            nameLabel.setText(bugemon.getName() + " (Lv. " + bugemon.getLevel() + ") ");
            hpBar.setProgress((double) bugemon.getCurrentHP() / bugemon.getMaxHP());
            hpLabel.setText("HP: " + bugemon.getCurrentHP() + "/" + bugemon.getMaxHP());
            updateSprite(bugemon.getImagePath());
            updateTypeIcon(bugemon.getType());
        } else {
            clear();
            nameLabel.setText("Aucun Bugémon actif");
            hpLabel.setText("HP: 0/0");
        }
    }

    /**
     * Clears the display values.
     */
    public void clear() {
        nameLabel.setText("");
        hpBar.setProgress(0.0);
        hpLabel.setText("");
        sprite.setImage(null);
        typeIcon.setImage(null);
    }

    /**
     * Updates a sprite image from a direct image path.
     */
    private void updateSprite(String path) {
        sprite.setImage(path != null && !path.isEmpty() ? new Image(path) : null);
    }

    /**
     * Updates the type icon for a Bugémon.
     */
    private void updateTypeIcon(Type type) {
        String path = getTypeImagePath(type);
        typeIcon.setImage(path != null
                ? new Image(getClass().getResource(path).toExternalForm())
                : null);
    }

    /**
     * Returns the classpath image path for {@code type}, or {@code null} if unknown.
     */
    private String getTypeImagePath(Type type) {
        if (type == null) return null;
        return switch (type) {
            case PYRO -> Config.TYPE_PYRO_PATH;
            case FLORA -> Config.TYPE_FLORA_PATH;
            case AQUA -> Config.TYPE_AQUA_PATH;
            case LITHO -> Config.TYPE_LITHO_PATH;
            default -> null;
        };
    }
}