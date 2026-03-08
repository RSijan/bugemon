package ulb.views.team;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import ulb.controllers.team.TeamManagementController;
import ulb.models.bugemon.Bugemon;
import ulb.models.parsers.BugemonParser;
import ulb.models.team.BugemonSelector;
import ulb.views.View;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

import static ulb.config.Config.TEAM_MANAGEMENT_FXML_PATH;

public class TeamManagementView extends View implements Initializable {

    private TeamManagementController controller;
    public BugemonSelector bugemonSelector;

    @FXML private GridPane teamGrid;
    @FXML private GridPane availableGrid;
    @FXML private Button continueButton;

    public TeamManagementView() throws IOException {
        super(TEAM_MANAGEMENT_FXML_PATH);
        // Le clic sur le bouton appelle la méthode du contrôleur
        this.continueButton.setOnAction(e -> {
            if (controller != null) controller.confirmTeam();
        });
    }

    public void setController(TeamManagementController controller) {
        this.controller = controller;
    }

    public void reset() {
        this.bugemonSelector = new BugemonSelector();
        fillGridTeam();
        displayCatalog();
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.bugemonSelector = new BugemonSelector();
        fillGridTeam();
        displayCatalog();
    }

    private void fillGridTeam() {
        teamGrid.getChildren().clear();
        List<Bugemon> teamMembers = this.bugemonSelector.getCurrentTeam().getMembers();

        int col = 0, row = 0;
        for (int i = 0; i < 6; i++) {
            StackPane slot = new StackPane();
            slot.setPrefSize(100, 100);
            slot.setStyle("-fx-border-color: #444444; -fx-border-width: 2; -fx-background-color: rgba(0,0,0,0.05); -fx-border-radius: 5;");

            if (i < teamMembers.size()) {
                Bugemon b = teamMembers.get(i);
                VBox container = new VBox(5);
                container.setAlignment(javafx.geometry.Pos.CENTER);

                ImageView sprite = new ImageView(new Image(Objects.requireNonNull(getClass().getResource(b.getImagePath())).toExternalForm()));
                sprite.setFitWidth(60);
                sprite.setFitHeight(60);

                Label nameLabel = new Label(b.getName());
                nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 10px;");

                container.getChildren().addAll(sprite, nameLabel);
                slot.getChildren().add(container);
            }
            teamGrid.add(slot, col++, row);
            if (col >= 3) { col = 0; row++; }
        }
    }

    private void displayCatalog() {
        availableGrid.getChildren().clear();
        List<Bugemon> bugedex = BugemonParser.extractBugedex();

        int col = 0, row = 0;
        for (Bugemon b : bugedex) {
            VBox vbox = new VBox(3);
            vbox.setAlignment(javafx.geometry.Pos.CENTER);

            ImageView sprite = new ImageView(new Image(Objects.requireNonNull(getClass().getResource(b.getImagePath())).toExternalForm()));
            sprite.setFitWidth(50);
            sprite.setFitHeight(50);

            Label nameLabel = new Label(b.getName());
            nameLabel.setStyle("-fx-font-size: 9px;");
            vbox.getChildren().addAll(sprite, nameLabel);

            StackPane cell = new StackPane(vbox);
            cell.setPadding(new javafx.geometry.Insets(5));
            updateCellStyle(cell, b);

            cell.setOnMouseClicked(event -> {
                handleSelection(b, cell);
            });

            availableGrid.add(cell, col++, row);
            if (col > 9) { col = 0; row++; }
        }
    }

    private void handleSelection(Bugemon b, StackPane cell) {
        boolean isInTeam = this.bugemonSelector.getCurrentTeam().getMembers().contains(b);

        if (isInTeam) {
            this.bugemonSelector.getCurrentTeam().removeBugemon(b);
        } else {
            if (!this.bugemonSelector.getCurrentTeam().addBugemon(b)) {
                // Animation si équipe pleine ou doublon (logique simplifiée)
                return;
            }
        }
        fillGridTeam();
        updateCellStyle(cell, b);
    }

    private void updateCellStyle(StackPane cell, Bugemon b) {
        if (this.bugemonSelector.getCurrentTeam().teamContains(b)) {
            cell.setStyle("-fx-background-color: rgba(255, 0, 0, 0.2); -fx-border-color: red; -fx-border-width: 2; -fx-cursor: hand;");
        } else {
            cell.setStyle("-fx-cursor: hand; -fx-background-color: transparent; -fx-border-color: transparent;");
        }
    }

    @Override
    protected String getTitle() {
        return "Gestion de l'équipe";
    }
}