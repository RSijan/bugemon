package ulb.views.bugedex;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import ulb.config.Config;
import ulb.models.bugemon.Bugemon;
import ulb.views.View;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class BugedexScreenView extends View implements Initializable {

    private Listener listener;

    @FXML private GridPane availableGrid;
    @FXML private Button titleScreenButton;

    public BugedexScreenView() throws IOException {
        super(Config.BUGEDEX_FXML_PATH);

        this.titleScreenButton.setOnAction(e -> {
            if (listener != null) listener.returnTitleScreen();
        });
    }

    public void displayCatalog(HashMap<Bugemon, Boolean> bugedex) {
        availableGrid.getChildren().clear();
        int col = 0;
        int row = 0;

        for (final Map.Entry<Bugemon, Boolean> entry : bugedex.entrySet()) {
            final Bugemon b = entry.getKey();
            final boolean unlocked = entry.getValue();

            final VBox vbox = new VBox(5);
            vbox.setAlignment(javafx.geometry.Pos.CENTER);

            String imagePath = unlocked ? b.getImagePath() : Config.OTHER_SPRITES_PATH + "lock.png";
            String displayName = unlocked ? b.getName() : "???";

            URL imageUrl = getClass().getResource(imagePath);
            if (imageUrl != null) {
                final ImageView sprite = new ImageView(new Image(imageUrl.toExternalForm()));
                sprite.setFitWidth(80);
                sprite.setFitHeight(80);
                sprite.setPreserveRatio(true);
                sprite.setSmooth(true);
                vbox.getChildren().add(sprite);
            }

            final Label nameLabel = new Label(displayName);
            nameLabel.setStyle("-fx-font-size: 9px;");
            vbox.getChildren().add(nameLabel);

            final StackPane cell = new StackPane(vbox);
            cell.setPadding(new javafx.geometry.Insets(10));
            cell.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

            cell.setPrefSize(120, 120);
            cell.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

            if (unlocked) {
                Tooltip infoTooltip = new Tooltip(buildBugemonTooltipText(b));
                infoTooltip.setStyle("-fx-font-size: 12px; -fx-background-color: rgba(30, 30, 30, 0.9); -fx-text-fill: white; -fx-padding: 10px;");
                infoTooltip.setShowDelay(javafx.util.Duration.millis(200));
                Tooltip.install(cell, infoTooltip);
            } else {
                cell.setOpacity(0.6);
                cell.setStyle("-fx-background-color: rgba(0,0,0,0.1);");
                Tooltip lockedTooltip = new Tooltip("Bugemon non débloqué");
                Tooltip.install(cell, lockedTooltip);
            }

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

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {}

    @Override
    protected String getTitle() { return "Bugédex"; }

    public void setListener(Listener listener) { this.listener = listener; }

    public interface Listener {
        void returnTitleScreen();
    }
}