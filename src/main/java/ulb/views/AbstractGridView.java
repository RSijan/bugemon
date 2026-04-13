package ulb.views;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import ulb.utils.Coordinates;
import ulb.utils.Tuple;

import java.io.IOException;
import java.util.ArrayList;
import java.util.function.BiConsumer;

/**
 * Base view for screens that render a grid of buttons and optional connection lines.
 * <p>
 * This class centralizes common JavaFX behavior used by grid-like screens: grid creation,
 * line drawing between cells, cell visibility updates, and title-screen button callback wiring.
 * Subclasses keep domain-specific behavior such as labels, styles, tooltips, keyboard handling,
 * and animations.
 * </p>
 */
public abstract class AbstractGridView extends View {

    @FXML
    protected HBox gridContainer;

    @FXML
    protected Pane lineContainer;

    @FXML
    protected Button titleScreenButton;

    protected final ArrayList<ArrayList<Button>> buttons;
    private Runnable onExitToTitle;

    /**
     * Creates a grid view from FXML and initializes shared callbacks.
     *
     * @param fxmlPath path to the FXML layout
     * @throws IOException if FXML loading fails
     */
    protected AbstractGridView(String fxmlPath) throws IOException {
        super(fxmlPath);
        this.buttons = new ArrayList<>();
        this.onExitToTitle = () -> {};
        if (titleScreenButton != null) {
            titleScreenButton.setOnAction(event -> onExitToTitle.run());
        }
    }

    /**
     * Builds the shared button grid structure and installs mouse callbacks.
     *
     * @param width number of columns
     * @param height number of rows
     * @param hSpacing horizontal spacing between columns; negative keeps current spacing
     * @param vSpacing vertical spacing between rows
     * @param onPrimaryClick callback for primary mouse click
     * @param onSecondaryClick callback for secondary mouse click; may be null
     */
    protected void buildGrid(int width, int height, double hSpacing, double vSpacing,
                             BiConsumer<Integer, Integer> onPrimaryClick,
                             BiConsumer<Integer, Integer> onSecondaryClick) {
        clearGrid();
        if (hSpacing >= 0) {
            gridContainer.setSpacing(hSpacing);
        }

        for (int x = 0; x < width; x++) {
            VBox row = new VBox(vSpacing);
            row.getStyleClass().add("transparentBackground");
            row.setAlignment(Pos.CENTER);
            ArrayList<Button> rowButtons = new ArrayList<>();
            for (int y = 0; y < height; y++) {
                Button button = new Button();
                int copyX = x;
                int copyY = y;
                button.setOnMouseClicked(ev -> {
                    if (ev.getButton() == MouseButton.PRIMARY) {
                        onPrimaryClick.accept(copyX, copyY);
                    } else if (ev.getButton() == MouseButton.SECONDARY && onSecondaryClick != null) {
                        onSecondaryClick.accept(copyX, copyY);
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
     * Draws a connection line between two cells.
     *
     * @param first first cell coordinates
     * @param second second cell coordinates
     */
    public void addLine(Coordinates first, Coordinates second) {
        var firstPos = getButtonPos(first, lineContainer);
        var secondPos = getButtonPos(second, lineContainer);
        var line = new Line(firstPos.first(), firstPos.second(), secondPos.first(), secondPos.second());
        line.setFill(Color.BLACK);
        lineContainer.getChildren().add(line);
    }

    /**
     * Removes all connection lines from the overlay pane.
     */
    public void clearLines() {
        lineContainer.getChildren().removeIf(Line.class::isInstance);
    }

    /**
     * Hides or shows a cell while preserving layout slot placement.
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     * @param visible visibility flag
     */
    protected void setGridCellVisible(int x, int y, boolean visible) {
        buttons.get(x).get(y).setVisible(visible);
    }

    /**
     * Replaces style classes matching a prefix with a target class.
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     * @param prefix class prefix to remove
     * @param styleClass class to add
     */
    protected void replaceCellStyleClass(int x, int y, String prefix, String styleClass) {
        Button button = buttons.get(x).get(y);
        button.getStyleClass().removeIf(it -> it.startsWith(prefix));
        button.getStyleClass().add(styleClass);
    }

    /**
     * Sets callback executed by the top-right title button.
     *
     * @param onExitToTitle callback to run; null is replaced by no-op
     */
    public void setOnExitToTitle(Runnable onExitToTitle) {
        this.onExitToTitle = onExitToTitle == null ? () -> {} : onExitToTitle;
    }

    /**
     * Computes center position of a button in target pane coordinates.
     *
     * @param buttonCoords button grid coordinates
     * @param targetPane pane providing coordinate space
     * @return center point as (x, y)
     */
    protected Tuple<Double, Double> getButtonPos(Coordinates buttonCoords, Pane targetPane) {
        var button = buttons.get(buttonCoords.getX()).get(buttonCoords.getY());
        var boundsInScene = button.localToScene(button.getBoundsInLocal());
        var boundsInTargetPane = targetPane.sceneToLocal(boundsInScene);
        return new Tuple<>(boundsInTargetPane.getCenterX(), boundsInTargetPane.getCenterY());
    }

    /**
     * Clears visual grid containers and cached buttons.
     */
    protected void clearGrid() {
        gridContainer.getChildren().clear();
        buttons.clear();
    }
}

