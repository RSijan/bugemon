package ulb.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.BugemonSelection;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

public class TeamManagementScreen implements Initializable {

    @FXML
    private GridPane teamGrid;
    @FXML
    private GridPane availableGrid;
    private BugemonSelection all_bugemon;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        //Récupérer tous les Bugémons
        this.all_bugemon = new BugemonSelection(new ArrayList<>());

        // Affichage
        fillGridTeam();
        displayCatalog();
    }

    private void fillGridTeam() {

        List<Bugemon>team = this.all_bugemon.getAvailableBugemons();
        int col = 0;
        int row = 0;

        // A modifier
        for (int i = 0; i < Math.min(team.size(), 6); i++) {
            Bugemon b = team.get(i);

            ImageView sprite = new ImageView(new Image(Objects.requireNonNull(getClass().getResource(b.getImagePath())).toExternalForm()));
            sprite.setFitWidth(80);
            sprite.setFitHeight(80);

            // Ajouter à la grille
            teamGrid.add(sprite, col, row);

            col++;
            if (col >= 3) {
                col = 0;
                row++;
            }
        }
    }

    private void displayCatalog() {
        availableGrid.getChildren().clear();
        List<Bugemon> catalogue = all_bugemon.getAvailableBugemons();

        int col = 0;
        int row = 0;

        for (Bugemon b : catalogue) {
            // Créer le cadre (ImageView)
            ImageView sprite = new ImageView(new Image(Objects.requireNonNull(getClass().getResource(b.getImagePath())).toExternalForm()));
            sprite.setFitWidth(60);
            sprite.setFitHeight(60);
            sprite.setStyle("-fx-cursor: hand;");



            availableGrid.add(sprite, col++, row);
            if (col > 9) { col = 0; row++; } // 8 bugémons par ligne
        }
    }
}