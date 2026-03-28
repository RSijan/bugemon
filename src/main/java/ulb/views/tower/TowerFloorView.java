package ulb.views.tower;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.config.Config;
import ulb.models.floorgenerator.Coordinates;
import ulb.utils.Tuple;
import ulb.views.View;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.function.BiConsumer;

public class TowerFloorView extends View implements Initializable {
    @FXML
    HBox gridContainer;
    @FXML
    Pane lineContainer;

    @NonNull ArrayList<ArrayList<Button>> buttons;

    public TowerFloorView() throws IOException {
        super(Config.TOWER_FLOOR_FXML_PATH);
        buttons = new ArrayList<>();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {}

    @Override
    protected String getTitle() {
        return "";
    }

    private void clear() {
        gridContainer.getChildren().clear();
        lineContainer.getChildren().clear();
        buttons.clear();
    }

    public void resetGrid(int w, int h, BiConsumer<Integer, Integer> onButtonClick) {
        clear();
        for (int x = 0; x < w; x++) {
            VBox row = new VBox(30.0);
            row.getStyleClass().add("transparentBackground");
            row.setAlignment(Pos.CENTER);

            ArrayList<Button> rowButtons = new ArrayList<>();
            for (int y = 0; y < h; y++) {
                Button button = new Button();
                int copyX = x;
                int copyY = y;
                button.setOnMouseClicked((ev) -> {
                    if (ev.getButton() == MouseButton.PRIMARY) {
                        onButtonClick.accept(copyX, copyY);
                    }
                });
                button.setMinWidth(60.0);
                button.setMaxWidth(Double.MAX_VALUE);
                button.setAlignment(Pos.CENTER);
                row.getChildren().add(button);
                rowButtons.add(button);
            }
            gridContainer.getChildren().add(row);
            buttons.add(rowButtons);
        }
    }

    public void setCellLabel(int x, int y, String label) {
        buttons.get(x).get(y).setText(label);
    }

    public void setCellAccessibility(int x, int y, boolean accessible) {
        buttons.get(x).get(y).setDisable(!accessible);
    }

    public void setCellStyleClass(int x, int y, String styleClass) {
        buttons.get(x).get(y).getStyleClass().removeIf(it -> it.startsWith("room-"));
        buttons.get(x).get(y).getStyleClass().add(styleClass);
    }

    private Tuple<Double, Double> getButtonPos(Coordinates buttonCoords) {
        var button = buttons.get(buttonCoords.x).get(buttonCoords.y);
        var boundsInParent = button.getBoundsInParent();
        var boundsInHbox = button.getParent().localToParent(boundsInParent);
        var boundsInStackPane = button.getParent().getParent().localToParent(boundsInHbox);
        return new Tuple<>(boundsInStackPane.getCenterX(), boundsInStackPane.getCenterY());
    }

    public void addLine(Coordinates first, Coordinates second) {
        var firstPos = getButtonPos(first);
        var secondPos = getButtonPos(second);

        System.out.println("Created: " + firstPos + ", " + secondPos);

        var line = new Line(
                firstPos.first(), firstPos.second(),
                secondPos.first(), secondPos.second()
        );
        line.setFill(Color.BLACK);

        lineContainer.getChildren().add(line);
    }
}
