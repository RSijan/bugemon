package ulb.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.BugemonSelector;

import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

public class TeamManagementScreen implements Initializable {

    @FXML
    private GridPane teamGrid;
    @FXML
    private GridPane availableGrid;
    private BugemonSelector bugemonSelector;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.bugemonSelector = new BugemonSelector();

        fillGridTeam();
        displayCatalog();
    }

    private void fillGridTeam() {
        teamGrid.getChildren().clear();
        List<Bugemon> teamMembers = this.bugemonSelector.getCurrentTeam().getMembers();

        int col = 0;
        int row = 0;

        for (int i = 0; i < 6; i++) {
            javafx.scene.layout.StackPane slot = new javafx.scene.layout.StackPane();
            slot.setPrefSize(100, 100);
            slot.setStyle("-fx-border-color: #444444; -fx-border-width: 2; -fx-background-color: rgba(0,0,0,0.05); -fx-border-radius: 5;");

            if (i < teamMembers.size()) {
                Bugemon b = teamMembers.get(i);

                javafx.scene.layout.VBox container = new javafx.scene.layout.VBox(5);
                container.setAlignment(javafx.geometry.Pos.CENTER);

                ImageView sprite = new ImageView(new Image(Objects.requireNonNull(getClass().getResource(b.getImagePath())).toExternalForm()));
                sprite.setFitWidth(60);
                sprite.setFitHeight(60);

                javafx.scene.control.Label nameLabel = new javafx.scene.control.Label(b.getName());
                nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 10px;");

                container.getChildren().addAll(sprite, nameLabel);
                slot.getChildren().add(container);
            }

            teamGrid.add(slot, col, row);
            col++;
            if (col >= 3) { col = 0; row++; }
        }
    }

    private void displayCatalog() {
        availableGrid.getChildren().clear();
        List<Bugemon> bugedex = this.bugemonSelector.getAvailableBugemons();

        int col = 0;
        int row = 0;

        for (Bugemon b : bugedex) {
            javafx.scene.layout.VBox vbox = new javafx.scene.layout.VBox(3);
            vbox.setAlignment(javafx.geometry.Pos.CENTER);

            ImageView sprite = new ImageView(new Image(Objects.requireNonNull(getClass().getResource(b.getImagePath())).toExternalForm()));
            sprite.setFitWidth(50);
            sprite.setFitHeight(50);

            javafx.scene.control.Label nameLabel = new javafx.scene.control.Label(b.getName());
            nameLabel.setStyle("-fx-font-size: 9px;");

            vbox.getChildren().addAll(sprite, nameLabel);

            javafx.scene.layout.StackPane cell = new javafx.scene.layout.StackPane();
            cell.getChildren().add(vbox);
            cell.setPadding(new javafx.geometry.Insets(5));

            if (this.bugemonSelector.getCurrentTeam().teamContains(b)) {
                cell.setStyle("-fx-background-color: rgba(255, 0, 0, 0.2); -fx-border-color: red; -fx-border-width: 2; -fx-cursor: hand;");
            } else {
                cell.setStyle("-fx-cursor: hand;");
            }

            cell.setOnMouseClicked(event -> {
                boolean isCurrentCellSelected = isThisSpecificInstanceInTeam(b);
                boolean isSpeciesAlreadyInTeam = this.bugemonSelector.getCurrentTeam().teamContains(b);

                if (isCurrentCellSelected) {
                    // If this specific bugemon is selected, remove it
                    if (this.bugemonSelector.getCurrentTeam().removeBugemon(b)) {
                        fillGridTeam();
                        cell.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand;");
                    }
                } else if (isSpeciesAlreadyInTeam) {
                    // If the same bugemon is already selected, visual feedback
                    triggerDuplicateWarning(cell);
                } else {
                    // Bugemon not in team, add it
                    if (this.bugemonSelector.getCurrentTeam().addBugemon(b)) {
                        fillGridTeam();
                        cell.setStyle("-fx-background-color: rgba(255, 0, 0, 0.2); -fx-border-color: red; -fx-border-width: 2; -fx-cursor: hand;");
                    } else {
                        triggerMaxSizeWarning(cell);
                    }
                }
            });

            availableGrid.add(cell, col++, row);
            if (col > 9) { col = 0; row++; }
        }
    }

    private void triggerDuplicateWarning(StackPane cell) {
        cell.setStyle("-fx-background-color: rgba(255, 165, 0, 0.4); -fx-border-color: orange; -fx-border-width: 2; -fx-cursor: wait;");

        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(500));
        pause.setOnFinished(e -> cell.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand;"));
        pause.play();
    }

    private void triggerMaxSizeWarning(StackPane cell) {
        cell.setStyle("-fx-background-color: rgba(0,166,255,0.4); -fx-border-color: #0099ff; -fx-border-width: 2; -fx-cursor: wait;");

        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(500));
        pause.setOnFinished(e -> cell.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand;"));
        pause.play();
    }

    private boolean isThisSpecificInstanceInTeam(Bugemon b) {
        // Checks if memory address of bugemon is in members list
        return this.bugemonSelector.getCurrentTeam().getMembers().stream().anyMatch(member -> member == b);
    }
}