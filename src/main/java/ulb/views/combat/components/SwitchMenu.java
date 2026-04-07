package ulb.views.combat.components;

import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import java.util.List;

/**
 * Represents the switch menu UI component in the combat screen.
 * Manages the visibility and labels of Bugemon switch buttons
 * based on the current player team composition.
 */
public class SwitchMenu {

    private final List<Button> buttons;
    private final Pane container;

    /**
     * Constructs a SwitchMenu with the given container pane and switch buttons.
     *
     * @param container the pane that wraps the switch menu
     * @param buttons   the ordered list of buttons mapped to team slots
     */
    public SwitchMenu(final Pane container, final List<Button> buttons) {
        this.container = container;
        this.buttons = List.copyOf(buttons);
    }

    /**
     * Displays the switch menu and updates each button to reflect
     * the current team. Buttons with no corresponding Bugemon are hidden.
     *
     * @param names the ordered list of Bugemon names to display
     */
    public void show(final List<String> names) {
        for (int i = 0; i < buttons.size(); i++) {
            Button button = buttons.get(i);
            if (i < names.size()) {
                button.setText(names.get(i));
                button.setVisible(true);
            } else {
                button.setVisible(false);
            }
        }
        container.setVisible(true);
    }

}
