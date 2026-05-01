package ulb.views.team;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import ulb.models.bugemon.Bugemon;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Renderer responsible for populating the Bugemon catalog grid.
 * Displays the available Bugemons, handles their tooltips, and manages
 * the visual cell styles (e.g., selection feedback, warnings).
 */
public class CatalogRenderer {

    private final GridPane availableGrid;
    private final CatalogInteractionListener interactionListener;

    /**
     * Interface for communicating selection events back to the main view.
     */
    public interface CatalogInteractionListener {
        /** Triggered when a Bugemon cell is clicked. */
        void onBugemonClicked(Bugemon b, StackPane cell);

        /** Checks if a specific instance of a Bugemon is already in the team. */
        boolean isInstanceInTeam(Bugemon b);
    }

    public CatalogRenderer(GridPane availableGrid, CatalogInteractionListener interactionListener) {
        this.availableGrid = availableGrid;
        this.interactionListener = interactionListener;
    }

    /**
     * Populates the grid containing all unlocked Bugemons, displaying their names and descriptions.
     * Sets up click listeners for each cell to handle selection logic and applies styles.
     *
     * @param bugedex the map of all Bugemons and their unlock status
     */
    public void render(HashMap<Bugemon, Boolean> bugedex) {
        availableGrid.getChildren().clear();
        int col = 0;
        int row = 0;
        for (final Map.Entry<Bugemon, Boolean> entry : bugedex.entrySet()) {
            final Bugemon b = entry.getKey();
            final boolean unlocked = entry.getValue();

            if (!unlocked) { continue; }

            final VBox vbox = new VBox(3);
            vbox.setAlignment(Pos.CENTER);

            URL imageUrl = getClass().getResource(b.getImagePath());
            if (imageUrl != null) {
                final ImageView sprite = new ImageView(new Image(imageUrl.toExternalForm()));
                sprite.setFitWidth(50);
                sprite.setFitHeight(50);
                vbox.getChildren().add(sprite);
            }

            final Label nameLabel = new Label(b.getName());
            nameLabel.setStyle("-fx-font-size: 9px;");
            vbox.getChildren().add(nameLabel);

            final StackPane cell = new StackPane(vbox);
            cell.setPadding(new Insets(5));

            updateCellStyle(cell, b);

            cell.setOnMouseClicked(event -> interactionListener.onBugemonClicked(b, cell));

            Tooltip infoTooltip = new Tooltip(buildBugemonTooltipText(b));
            infoTooltip.setStyle("-fx-font-size: 12px; -fx-background-color: rgba(30, 30, 30, 0.9); -fx-text-fill: white; -fx-padding: 10px;");
            infoTooltip.setShowDelay(Duration.millis(200));
            Tooltip.install(cell, infoTooltip);

            availableGrid.add(cell, col++, row);
            if (col > 9) {
                col = 0;
                row++;
            }
        }
    }

    private String buildBugemonTooltipText(Bugemon b) {
        StringBuilder sb = new StringBuilder();
        sb.append(b.getName()).append(" (Type : ").append(b.getType()).append(")\n");
        sb.append("--------------------------\n");
        sb.append("PV : ").append(b.getMaxHP()).append("\n");
        sb.append("Attaque : ").append(b.getAttack()).append("\n");
        sb.append("Défense : ").append(b.getDefense()).append("\n");
        sb.append("Initiative : ").append(b.getInitiative()).append("\n");
        sb.append("--------------------------\n");
        sb.append("Attaques :\n");

        if (b.getMoveSet() != null && !b.getMoveSet().isEmpty()) {
            for (var attack : b.getMoveSet()) {
                sb.append("- ").append(attack.getName()).append("\n");
            }
        } else {
            sb.append("Aucune attaque connue.");
        }

        return sb.toString();
    }

    /**
     * Updates the visual style of a catalog cell based on its selection status.
     *
     * @param cell the cell UI component.
     * @param b    the Bugemon associated with the cell.
     */
    public void updateCellStyle(final StackPane cell, final Bugemon b) {
        if (interactionListener.isInstanceInTeam(b)) {
            cell.setStyle("-fx-background-color: rgba(255, 0, 0, 0.2); -fx-border-color: red; -fx-border-width: 2; -fx-cursor: hand;");
        } else {
            cell.setStyle("-fx-cursor: hand; -fx-background-color: transparent; -fx-border-color: transparent;");
        }
    }

    /**
     * Triggers a brief orange flash on the cell to warn that the species is already in the team.
     *
     * @param cell the target cell.
     * @param b    the Bugemon instance.
     */
    public void triggerDuplicateWarning(final StackPane cell, final Bugemon b) {
        cell.setStyle("-fx-background-color: rgba(255, 165, 0, 0.4); -fx-border-color: orange; -fx-border-width: 2; -fx-cursor: wait;");
        final PauseTransition pause = new PauseTransition(Duration.millis(500));
        pause.setOnFinished(e -> updateCellStyle(cell, b));
        pause.play();
    }

    /**
     * Triggers a brief blue flash on the cell to warn that the team has reached its maximum size.
     *
     * @param cell the target cell.
     * @param b    the Bugemon instance.
     */
    public void triggerMaxSizeWarning(final StackPane cell, final Bugemon b) {
        cell.setStyle("-fx-background-color: rgba(0,166,255,0.4); -fx-border-color: #0099ff; -fx-border-width: 2; -fx-cursor: wait;");
        final PauseTransition pause = new PauseTransition(Duration.millis(500));
        pause.setOnFinished(e -> updateCellStyle(cell, b));
        pause.play();
    }
}