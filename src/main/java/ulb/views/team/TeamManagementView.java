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
import ulb.models.bugemon.Bugemon;
import ulb.views.View;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.stream.Stream;

import static ulb.config.Config.TEAM_MANAGEMENT_FXML_PATH;

public class TeamManagementView extends View implements Initializable {

    private Listener listener;

    @FXML
    private GridPane teamGrid;

    @FXML
    private GridPane availableGrid;

    @FXML
    private Button continueButton;

    public TeamManagementView() throws IOException {
        super(TEAM_MANAGEMENT_FXML_PATH);
        this.continueButton.setOnAction(e -> {
            if (listener != null)
                listener.confirmTeam();
        });
    }

    public void reset() {
        fillGridTeam();
        displayCatalog();
    }

    private void fillGridTeam() {
        teamGrid.getChildren().clear();
        List<Bugemon> teamMembers = this.listener.getCurrentTeam();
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
            if (col >= 3) {
                col = 0;
                row++;
            }
        }
    }

    private void displayCatalog() {
        availableGrid.getChildren().clear();
        List<Bugemon> bugedex = this.listener.getBugedex();
        int col = 0, row = 0;
        for (Bugemon b : bugedex) {
            javafx.scene.layout.VBox vbox = new javafx.scene.layout.VBox(3);
            vbox.setAlignment(javafx.geometry.Pos.CENTER);
            ImageView sprite = new ImageView(new Image(Objects.requireNonNull(getClass().getResource(b.getImagePath())).toExternalForm()));
            sprite.setFitWidth(50);
            sprite.setFitHeight(50);
            javafx.scene.control.Label nameLabel = new javafx.scene.control.Label(b.getName());
            nameLabel.setStyle("-fx-font-size: 9px;");
            vbox.getChildren().addAll(sprite, nameLabel);
            javafx.scene.layout.StackPane cell = new javafx.scene.layout.StackPane(vbox);
            cell.setPadding(new javafx.geometry.Insets(5));
            updateCellStyle(cell, b);
            cell.setOnMouseClicked(event -> handleSelection(b, cell));
            availableGrid.add(cell, col++, row);
            if (col > 9) {
                col = 0;
                row++;
            }
        }
    }

    private void handleSelection(Bugemon b, javafx.scene.layout.StackPane cell) {
        boolean isCurrentCellSelected = isThisSpecificInstanceInTeam(b);
        boolean isSpeciesAlreadyInTeam = this.listener.isSelected(b);
        if (isCurrentCellSelected) {
            // This specific bugemon is selected, we remove it
            if (this.listener.removeBugemon(b)) {
                fillGridTeam();
                updateCellStyle(cell, b);
            }
        } else if (isSpeciesAlreadyInTeam) {
            // A bugemon of the same species is already selected, we trigger a visual feedback
            triggerDuplicateWarning(cell, b);
        } else {
            // None of the cases above, we try to add the bugemon
            if (this.listener.addBugemon(b)) {
                fillGridTeam();
                updateCellStyle(cell, b);
            } else {
                // If the add has failed
                triggerMaxSizeWarning(cell, b);
            }
        }
    }

    private void updateCellStyle(javafx.scene.layout.StackPane cell, Bugemon b) {
        if (isThisSpecificInstanceInTeam(b)) {
            cell.setStyle("-fx-background-color: rgba(255, 0, 0, 0.2); -fx-border-color: red; -fx-border-width: 2; -fx-cursor: hand;");
        } else {
            cell.setStyle("-fx-cursor: hand; -fx-background-color: transparent; -fx-border-color: transparent;");
        }
    }

    private void triggerDuplicateWarning(javafx.scene.layout.StackPane cell, Bugemon b) {
        cell.setStyle("-fx-background-color: rgba(255, 165, 0, 0.4); -fx-border-color: orange; -fx-border-width: 2; -fx-cursor: wait;");
        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(500));
        pause.setOnFinished(e -> updateCellStyle(cell, b));
        pause.play();
    }

    private void triggerMaxSizeWarning(javafx.scene.layout.StackPane cell, Bugemon b) {
        cell.setStyle("-fx-background-color: rgba(0,166,255,0.4); -fx-border-color: #0099ff; -fx-border-width: 2; -fx-cursor: wait;");
        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(500));
        pause.setOnFinished(e -> updateCellStyle(cell, b));
        pause.play();
    }

    private boolean isThisSpecificInstanceInTeam(Bugemon b) {
        return this.listener.getCurrentTeamStream().anyMatch(member -> member == b);
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    @Override
    protected String getTitle() {
        return "Gestion de l'équipe";
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public interface Listener {

        void confirmTeam();
        List<Bugemon> getCurrentTeam();
        Stream<Bugemon> getCurrentTeamStream();
        List<Bugemon> getBugedex();
        boolean isSelected(Bugemon b);
        boolean removeBugemon(Bugemon b);
        boolean addBugemon(Bugemon b);
    }
}
