package ulb.views.team;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import ulb.models.bugemon.Bugemon;

import java.util.List;
import java.util.Objects;

/**
 * Renderer responsible for populating the active team grid.
 * It visualizes the current selection of Bugemons in a formatted grid.
 */
public class ActiveTeamRenderer {

    private final GridPane teamGrid;

    public ActiveTeamRenderer(GridPane teamGrid) {
        this.teamGrid = teamGrid;
    }

    /**
     * Populates the 3x2 grid representing the current active team.
     * <p>
     * Displays a maximum of 6 slots. If a slot is occupied, it shows the Bugemon's
     * sprite and name; otherwise, it remains as a styled empty slot.
     * </p>
     *
     * @param teamMembers the list of Bugemons currently selected for the team
     */
    public void render(List<Bugemon> teamMembers) {
        teamGrid.getChildren().clear();
        int col = 0;
        int row = 0;
        for (int i = 0; i < 6; i++) {
            final StackPane slot = new StackPane();
            slot.setPrefSize(100, 100);
            slot.setStyle("-fx-border-color: #444444; -fx-border-width: 2; -fx-background-color: rgba(0,0,0,0.05); -fx-border-radius: 5;");

            if (i < teamMembers.size()) {
                final Bugemon b = teamMembers.get(i);
                final VBox container = new VBox(5);
                container.setAlignment(Pos.CENTER);

                final ImageView sprite = new ImageView(new Image(Objects.requireNonNull(getClass().getResource(b.getImagePath())).toExternalForm()));
                sprite.setFitWidth(60);
                sprite.setFitHeight(60);

                final Label nameLabel = new Label(b.getName());
                nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 10px;");

                container.getChildren().addAll(sprite, nameLabel);
                slot.getChildren().add(container);
            }

            teamGrid.add(slot, col++, row);
            if (col >= 3) {
                col = 0;
                row++;
            }
        }
    }
}