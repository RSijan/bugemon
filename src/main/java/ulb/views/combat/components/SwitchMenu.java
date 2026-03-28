package ulb.views.combat.components;

import javafx.scene.control.Button;
import javafx.scene.layout.Pane;

import java.util.List;

public class SwitchMenu {

    private final List<Button> buttons;
    private final Pane container;

    public SwitchMenu(Pane container, List<Button> buttons) {
        this.container = container;
        this.buttons = List.copyOf(buttons);
    }

    public void show(List<String> names) {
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

    public void hide() {
        container.setVisible(false);
    }
}
