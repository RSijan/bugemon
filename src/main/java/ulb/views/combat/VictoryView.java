package ulb.views.combat;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import ulb.controllers.combat.VictoryController;
import ulb.views.View;

import java.io.IOException;

import static ulb.config.Config.VICTORY_SCREEN_FXML_PATH;

public class VictoryView extends View {

    private VictoryController victoryController;

    @FXML
    private Button continueButton;
    @FXML
    private Label totalXpLabel;
    @FXML
    private VBox bugemonListFighter;

    public VictoryView() throws IOException {
        super(VICTORY_SCREEN_FXML_PATH);
    }

    public void setVictoryController(VictoryController victoryController) {
        this.victoryController = victoryController;
        this.continueButton.setOnAction(e -> {
            try {
                victoryController.continueGame();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
    }
    // Fonction pour remplir l'interface avec les données reçues du contrôleur
    public void displayStats(int totalXp, java.util.List<String> bugemonLines) {
        totalXpLabel.setText("XP gagnée : +" + totalXp);
        bugemonListFighter.getChildren().clear();

        for (String line : bugemonLines) {
            Label lbl = new Label(line);
            lbl.setStyle("-fx-font-size: 18;");
            bugemonListFighter.getChildren().add(lbl);
        }
    }

    @Override
    protected String getTitle() {
        return "Victoire";
    }
}
