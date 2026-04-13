package ulb.views.skilltree;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;
import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.config.Config;
import ulb.views.AbstractGridView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.function.BiConsumer;


/**
 * JavaFX view for displaying and interacting with the skill tree screen.
 * <p>
 * This view is responsible for rendering the node button grid, drawing
 * prerequisite lines between nodes, showing node labels/tooltips, and exposing
 * UI callbacks for mouse interactions and navigation back to the title screen.
 * </p>
 */
public class SkillTreeView extends AbstractGridView {

    @FXML
    Label pointLabel;

    public static final double HBOX_HORIZONTAL_SPACING = 60.0;
    public static final double VBOX_VERTICAL_SPACING = 60.0;
    public static final double TOOLTIP_SHOW_DELAY = 30;

    /**
     * Creates the skill tree view from its FXML layout and initializes
     * default UI callbacks.
     *
     * @throws IOException if the FXML resource cannot be loaded
     */
    public SkillTreeView() throws IOException {
        super(Config.SKILL_TREE_SCREEN_FXML_PATH);
    }

    /**
     * Rebuilds the button grid with the provided dimensions and mouse handlers.
     * <p>
     * A primary click triggers {@code onLeftClick}, while a secondary click
     * triggers {@code onRightClick} for the corresponding cell coordinates.
     * </p>
     *
     * @param w grid width in columns
     * @param h grid height in rows
     * @param onLeftClick callback invoked on left-click with (x, y)
     * @param onRightClick callback invoked on right-click with (x, y)
     */
    public void resetGrid(int w, int h, BiConsumer<Integer, Integer> onLeftClick, BiConsumer<Integer, Integer> onRightClick) {
        buildGrid(w, h, HBOX_HORIZONTAL_SPACING, VBOX_VERTICAL_SPACING, onLeftClick, onRightClick);
    }

    /**
     * Hides or shows a cell. Hidden cells stay in the layout (invisible) so that
     * sibling positions — and thus the line coordinates — remain stable.
     */
    public void setNodeVisible(int x, int y, boolean visible) {
        setGridCellVisible(x, y, visible);
    }

    /**
     * Replaces the node-related CSS class of a button.
     *
     * @param x node x coordinate in the view grid
     * @param y node y coordinate in the view grid
     * @param styleClass CSS class to apply (typically prefixed with {@code node-})
     */
    public void setCellStyleClass(int x, int y, String styleClass) {
        replaceCellStyleClass(x, y, "node-", styleClass);
    }

    /**
     * Sets the displayed text of a node button.
     *
     * @param x node x coordinate in the view grid
     * @param y node y coordinate in the view grid
     * @param label text to display
     */
    public void setNodeLabel(int x, int y, String label) {
        buttons.get(x).get(y).setText(label);
    }

    /**
     * Sets or clears the tooltip of a node button.
     *
     * @param x node x coordinate in the view grid
     * @param y node y coordinate in the view grid
     * @param text tooltip text; null/blank removes the tooltip
     */
    public void setNodeTooltip(int x, int y, String text) {
        Button button = buttons.get(x).get(y);
        if (text == null || text.isBlank()) {
            button.setTooltip(null);
            return;
        }
        Tooltip tooltip = new Tooltip(text);
        tooltip.setShowDelay(Duration.millis(TOOLTIP_SHOW_DELAY));

        button.setTooltip(tooltip);
    }

    /**
     * Updates the label showing available and total skill points.
     *
     * @param availablePoints currently unspent points
     * @param totalPoints total points budget displayed to the player
     */
    public void setPointsLabel(int availablePoints, int totalPoints) {
        pointLabel.setText("Points disponibles : " + availablePoints + "/" + totalPoints);
    }


    /**
     * Returns the stage title for this view.
     *
     * @return window title text
     */

    @Override
    protected String getTitle() {
        return "Skill Tree";
    }

    public interface Listener {
        void showTitleScreen();
    }
}
