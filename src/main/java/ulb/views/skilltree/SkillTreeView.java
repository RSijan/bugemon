package ulb.views.skilltree;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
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
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

public class SkillTreeView extends View  implements Initializable {

    @FXML
    HBox gridContainer;

    @FXML
    Pane lineContainer;

    @FXML
    Label pointLabel;

    @NonNull
    ArrayList<ArrayList<Button>> buttons;

    public final double HBOX_HORIZONTAL_SPACING = 60.0;
    public final double VBOX_VERTICAL_SPACING = 60.0;
    public final double TOOLTIP_SHOW_DELAY = 30;

    public SkillTreeView() throws IOException {
        super(Config.SKILL_TREE_SCREEN_FXML_PATH);
        buttons = new ArrayList<>();
    }

    public void resetGrid(int w, int h, BiConsumer<Integer, Integer> onLeftClick, BiConsumer<Integer, Integer> onRightClick) {
        clear();
        gridContainer.setSpacing(HBOX_HORIZONTAL_SPACING);
        for (int x = 0; x < w; x++) {
            VBox row = new VBox(VBOX_VERTICAL_SPACING); //TODO make constant
            row.getStyleClass().add("transparentBackground");
            row.setAlignment(Pos.CENTER);
            ArrayList<Button> rowButtons = new ArrayList<>();
            for (int y = 0; y < h; y++) {
                Button button = new Button();
                int copyX = x;
                int copyY = y;
                button.setOnMouseClicked((ev) -> {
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

    public void addLine(Coordinates first, Coordinates second) {
        var firstPos = getButtonPos(first, lineContainer);
        var secondPos = getButtonPos(second, lineContainer);
        var line = new Line(firstPos.first(), firstPos.second(), secondPos.first(), secondPos.second());
        line.setFill(Color.BLACK);
        lineContainer.getChildren().add(line);
    }

    private Tuple<Double, Double> getButtonPos(Coordinates buttonCoords, Pane targetPane) {
        var button = buttons.get(buttonCoords.x).get(buttonCoords.y);
        var boundsInScene = button.localToScene(button.getBoundsInLocal());
        var boundsInTargetPane = targetPane.sceneToLocal(boundsInScene);
        return new Tuple<>(boundsInTargetPane.getCenterX(), boundsInTargetPane.getCenterY());
    }

    public void clearLines() {
        lineContainer.getChildren().removeIf(node -> node instanceof Line);
    }

    private void clear() {
        gridContainer.getChildren().clear();
        buttons.clear();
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

    public void setCellStyleClass(int x, int y, String styleClass) {
        buttons.get(x).get(y).getStyleClass().removeIf(it -> it.startsWith("node-"));
        buttons.get(x).get(y).getStyleClass().add(styleClass);
    }

    public void setNodeLabel(int x, int y, String label) {
        buttons.get(x).get(y).setText(label);
    }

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

    public void setPointsLabel(int availablePoints, int totalPoints) {
        pointLabel.setText("Points disponibles : " + availablePoints + "/" + totalPoints);
    }

    @Override
    protected String getTitle() {
        return "Skill Tree";
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    public interface Listener {
        String getName(Coordinates coordinates);
        String getDescription(Coordinates coordinates);
        Boolean isActive(Coordinates coordinates);
        Boolean isAvailable(Coordinates coordinates);
        Boolean isBlocked(Coordinates coordinates);
        Boolean exists(Coordinates coordinates);
        void addPoint(Coordinates coordinates);
        void removePoint(Coordinates coordinates);
        int getAvailablePoints();
        int getTotalPoints();
        int getCurrentLevel(Coordinates coordinates);
        int getMaxLevel(Coordinates coordinates);
        int getCost(Coordinates coordinates);
        Stream<Coordinates> getParents(Coordinates coordinates);

    }
}
