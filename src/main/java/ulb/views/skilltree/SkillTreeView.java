package ulb.views.skilltree;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.util.Duration;
import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.config.Config;
import ulb.utils.Coordinates;
import ulb.utils.Tuple;
import ulb.views.View;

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
public class SkillTreeView extends View {

    @FXML
    HBox gridContainer;

    @FXML
    Pane lineContainer;

    @FXML
    Label pointLabel;

    @FXML
    Button titleScreenButton;

    @NonNull
    ArrayList<ArrayList<Button>> buttons;
    private Runnable onExitToTitle;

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
        buttons = new ArrayList<>();
        onExitToTitle = () -> {};
        titleScreenButton.setOnAction(event -> onExitToTitle.run());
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
        clear();
        gridContainer.setSpacing(HBOX_HORIZONTAL_SPACING);
        for (int x = 0; x < w; x++) {
            VBox row = new VBox(VBOX_VERTICAL_SPACING);
            row.getStyleClass().add("transparentBackground");
            row.setAlignment(Pos.CENTER);
            ArrayList<Button> rowButtons = new ArrayList<>();
            for (int y = 0; y < h; y++) {
                Button button = new Button();
                int copyX = x;
                int copyY = y;
                button.setOnMouseClicked(ev -> {
                    if (ev.getButton() == MouseButton.PRIMARY) {
                        onLeftClick.accept(copyX, copyY);
                    } else if (ev.getButton() == MouseButton.SECONDARY) {
                        onRightClick.accept(copyX, copyY);
                    }
                });
                button.setMinWidth(60.0);
                button.setMinHeight(60.0);
                button.setMaxWidth(Double.MAX_VALUE);
                button.setAlignment(Pos.CENTER);
                button.setWrapText(false);
                row.getChildren().add(button);
                rowButtons.add(button);
            }
            gridContainer.getChildren().add(row);
            buttons.add(rowButtons);
        }
    }

    /**
     * Draws a line between two node buttons.
     *
     * @param first starting node coordinates in view space
     * @param second ending node coordinates in view space
     */
    public void addLine(Coordinates first, Coordinates second) {
        var firstPos = getButtonPos(first, lineContainer);
        var secondPos = getButtonPos(second, lineContainer);
        var line = new Line(firstPos.first(), firstPos.second(), secondPos.first(), secondPos.second());
        line.setFill(Color.BLACK);
        lineContainer.getChildren().add(line);
    }

    /**
     * Removes every previously drawn connection line from the overlay pane.
     */
    public void clearLines() {
        lineContainer.getChildren().removeIf(Line.class::isInstance);
    }

    /**
     * Hides or shows a cell. Hidden cells stay in the layout (invisible) so that
     * sibling positions — and thus the line coordinates — remain stable.
     */
    public void setNodeVisible(int x, int y, boolean visible) {
        Button btn = buttons.get(x).get(y);
        btn.setVisible(visible);
        // Keep managed=true so the layout is unaffected and line positions stay correct.
    }

    /**
     * Replaces the node-related CSS class of a button.
     *
     * @param x node x coordinate in the view grid
     * @param y node y coordinate in the view grid
     * @param styleClass CSS class to apply (typically prefixed with {@code node-})
     */
    public void setCellStyleClass(int x, int y, String styleClass) {
        buttons.get(x).get(y).getStyleClass().removeIf(it -> it.startsWith("node-"));
        buttons.get(x).get(y).getStyleClass().add(styleClass);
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
     * Sets the callback executed when the top-right title-screen button is clicked.
     *
     * @param onExitToTitle action to execute; null sets a safe no-op callback
     */
    public void setOnExitToTitle(Runnable onExitToTitle) {
        this.onExitToTitle = onExitToTitle == null ? () -> {} : onExitToTitle;
    }

    /**
     * Computes the center position of a node button relative to a target pane.
     * <p>
     * Used to draw connection lines in the line overlay pane.
     * </p>
     *
     * @param buttonCoords node coordinates in the view grid
     * @param targetPane pane used as coordinate space reference
     * @return tuple containing (centerX, centerY) in the target pane coordinate space
     */
    private Tuple<Double, Double> getButtonPos(Coordinates buttonCoords, Pane targetPane) {
        var button = buttons.get(buttonCoords.x).get(buttonCoords.y);
        var boundsInScene = button.localToScene(button.getBoundsInLocal());
        var boundsInTargetPane = targetPane.sceneToLocal(boundsInScene);
        return new Tuple<>(boundsInTargetPane.getCenterX(), boundsInTargetPane.getCenterY());
    }

    /**
     * Clears all node UI containers and cached button references before rebuilding the grid.
     */
    private void clear() {
        gridContainer.getChildren().clear();
        buttons.clear();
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
}
