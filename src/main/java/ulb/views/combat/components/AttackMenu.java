package ulb.views.combat.components;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;
import ulb.config.Config;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;

import java.util.List;

/**
 * Component managing the attack selection menu, handling button updates,
 * tooltips, and type effectiveness hints on hover.
 */
public class AttackMenu {
    private final GridPane menuPane;
    private final List<Button> attackButtons;
    private final Label effectivenessLabel;

    /**
     * Initializes the attack menu manager.
     */
    public AttackMenu(GridPane menuPane, List<Button> attackButtons, Label effectivenessLabel) {
        this.menuPane = menuPane;
        this.attackButtons = attackButtons;
        this.effectivenessLabel = effectivenessLabel;
    }

    /**
     * Populates the buttons and displays the attack menu.
     */
    public void show(List<Attack> attacks, Bugemon activeEnemy) {
        for (int i = 0; i < attackButtons.size(); i++) {
            Button btn = attackButtons.get(i);
            Attack atk = i < attacks.size() ? attacks.get(i) : null;
            setAttackButton(btn, atk);
            setupHover(btn, atk, activeEnemy);
        }
        menuPane.setVisible(true);
    }

    /**
     * Hides the attack menu and clears hover hints.
     */
    public void hide() {
        menuPane.setVisible(false);
        effectivenessLabel.setText("");
    }

    /**
     * Configures {@code button} for {@code attack}, or hides it if {@code null}.
     */
    private void setAttackButton(Button button, Attack attack) {
        if (attack == null) {
            button.setVisible(false);
            return;
        }
        button.setText(attack.getName());
        applyTypeIcon(button, attack.getType());
        button.setVisible(true);

        Tooltip attackTooltip = new Tooltip(buildAttackTooltipText(attack));
        attackTooltip.setStyle("-fx-font-size: 12px; -fx-background-color: rgba(30, 30, 30, 0.9); -fx-text-fill: white; -fx-padding: 10px;");
        attackTooltip.setShowDelay(Duration.millis(200));
        button.setTooltip(attackTooltip);
    }

    /**
     * Adds a small type icon to an attack button when available.
     */
    private void applyTypeIcon(Button button, Type type) {
        String path = getTypeImagePath(type);
        if (path == null) {
            button.setGraphic(null);
            return;
        }
        ImageView icon = new ImageView(new Image(getClass().getResource(path).toExternalForm()));
        icon.setFitWidth(16);
        icon.setFitHeight(16);
        button.setGraphic(icon);
    }

    /**
     * Wires hover handlers that display effectiveness hints.
     */
    private void setupHover(Button button, Attack attack, Bugemon enemy) {
        button.setOnMouseEntered(e -> showEffectiveness(attack, enemy));
        button.setOnMouseExited(e -> effectivenessLabel.setText(""));
    }

    /**
     * Displays a type-effectiveness hint for {@code attack} against the current enemy.
     */
    private void showEffectiveness(Attack attack, Bugemon enemy) {
        if (attack == null || enemy == null) {
            effectivenessLabel.setText("");
            return;
        }

        float multiplier = attack.effectivenessAgainst(enemy);
        if (multiplier == 1.5f) {
            effectivenessLabel.setText("Cette attaque est super efficace !");
            effectivenessLabel.setStyle("-fx-text-fill:green;-fx-font-weight:bold;-fx-font-size:16px;");
        } else if (multiplier == 0.75f) {
            effectivenessLabel.setText("Ce n'est pas très efficace...");
            effectivenessLabel.setStyle("-fx-text-fill:red;-fx-font-weight:bold;-fx-font-size:16px;");
        } else {
            effectivenessLabel.setText("...");
            effectivenessLabel.setStyle("-fx-text-fill:grey;-fx-font-weight:bold;-fx-font-size:16px;");
        }
    }

    /**
     * Builds the description tooltip for an attack.
     */
    private String buildAttackTooltipText(Attack attack) {
        return attack.getName() + " (Type : " + attack.getType() + ")\n" +
                "--------------------------\n" +
                "Puissance : " + attack.getPower() + "\n" +
                "--------------------------\n" +
                attack.getDescription();
    }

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