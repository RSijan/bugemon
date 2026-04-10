package ulb.views.team;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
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
import ulb.config.Config;

/**
 * View responsible for the team management interface.
 * <p>
 * This view allows players to select Bugemons from their collection (Bugedex)
 * to form a team of up to 6 members. it provides real-time visual feedback for
 * selection, duplicates, and team size limits.
 * </p>
 */
public class TeamManagementView extends View implements Initializable {

    private Listener listener;

    @FXML
    private GridPane teamGrid;

    @FXML
    private GridPane availableGrid;

    @FXML
    private Button continueButton;

    @FXML
    private Button saveButton;

    @FXML
    private Button loadButton;

    /**
     * Constructs the team management view and binds the confirmation button.
     *
     * @throws IOException if the FXML layout cannot be loaded.
     */
    public TeamManagementView() throws IOException {
        super(Config.TEAM_MANAGEMENT_FXML_PATH);
        this.continueButton.setOnAction(e -> {
            if (listener != null)
                listener.confirmTeam();
        });
        this.saveButton.setOnAction(e -> {
            if (listener != null) showSaveDialog();
        });

        this.loadButton.setOnAction(e -> {
            if (listener != null) showLoadDialog();
        });
    }

    /**
     * Refreshes the entire interface, including the current team grid and the available collection.
     */
    public void reset() {
        fillGridTeam();
        displayCatalog();
    }

    /**
     * Opens a dialog asking the player for a name under which to save the current team.
     * Delegates the actual save logic to the listener.
     */
    private void showSaveDialog() {
        final TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Sauvegarder l'équipe");
        dialog.setHeaderText("Entrez un nom pour votre équipe :");
        dialog.setContentText("Nom :");
        styleDialog(dialog.getDialogPane());

        dialog.showAndWait().ifPresent(name -> {
            final String trimmed = name.trim();
            if (trimmed.isEmpty()) {
                showWarningAlert("Nom invalide", "Le nom de l'équipe ne peut pas être vide.");
                return;
            }
            final boolean success = listener.saveTeam(trimmed);
            if (success) {
                showInfoAlert("Équipe sauvegardée", "L'équipe \"" + trimmed + "\" a bien été sauvegardée.");
            } else {
                showWarningAlert("Erreur de sauvegarde", "Impossible de sauvegarder l'équipe.");
            }
        });
    }

    /**
     * Opens a popup listing all saved teams and lets the player choose one to load.
     * Delegates the actual load logic to the listener.
     */
    private void showLoadDialog() {
        final List<String> savedTeams = listener.getSavedTeams();

        if (savedTeams == null || savedTeams.isEmpty()) {
            showInfoAlert("Aucune équipe sauvegardée", "Vous n'avez pas encore sauvegardé d'équipe.");
            return;
        }

        // Build dialog
        final Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Charger une équipe");
        dialog.setHeaderText("Choisissez une équipe à charger :");
        styleDialog(dialog.getDialogPane());

        // List of saved teams
        final ListView<String> listView = new ListView<>();
        listView.getItems().addAll(savedTeams);
        listView.setPrefSize(300, 200);
        listView.getSelectionModel().selectFirst();

        dialog.getDialogPane().setContent(listView);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK)
                return listView.getSelectionModel().getSelectedItem();
            return null;
        });

        dialog.showAndWait().ifPresent(selectedName -> {
            if (selectedName != null) {
                final boolean success = listener.loadTeam(selectedName);
                if (success) {
                    reset();
                    showInfoAlert("Équipe chargée", "L'équipe \"" + selectedName + "\" a bien été chargée.");
                } else {
                    showWarningAlert("Erreur de chargement", "Impossible de charger l'équipe \"" + selectedName + "\".");
                }
            }
        });
    }

    // ═══════════════════════════════════════════════════════════
    // ALERT HELPERS
    // ═══════════════════════════════════════════════════════════

    private void showInfoAlert(final String title, final String message) {
        final Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        styleDialog(alert.getDialogPane());
        alert.showAndWait();
    }

    private void showWarningAlert(final String title, final String message) {
        final Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        styleDialog(alert.getDialogPane());
        alert.showAndWait();
    }

    /**
     * Applies a consistent style to any dialog pane.
     *
     * @param pane the dialog pane to style.
     */
    private void styleDialog(final DialogPane pane) {
        pane.setStyle("-fx-font-size: 13px;");
    }

    /**
     * Populates the 3x2 grid representing the current active team.
     * <p>
     * Displays a maximum of 6 slots. If a slot is occupied, it shows the Bugemon's
     * sprite and name; otherwise, it remains as a styled empty slot.
     * </p>
     */
    private void fillGridTeam() {
        teamGrid.getChildren().clear();
        final List<Bugemon> teamMembers = this.listener.getCurrentTeam();
        int col = 0, row = 0;
        for (int i = 0; i < 6; i++) {
            final StackPane slot = new StackPane();
            slot.setPrefSize(100, 100);
            slot.setStyle("-fx-border-color: #444444; -fx-border-width: 2; -fx-background-color: rgba(0,0,0,0.05); -fx-border-radius: 5;");
            if (i < teamMembers.size()) {
                final Bugemon b = teamMembers.get(i);
                final VBox container = new VBox(5);
                container.setAlignment(javafx.geometry.Pos.CENTER);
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

    /**
     * Populates the grid containing all available Bugemons from the player's collection.
     * <p>
     * Sets up click listeners for each cell to handle selection logic and applies
     * styles based on whether a Bugemon is currently in the team.
     * </p>
     */
    private void displayCatalog() {
        availableGrid.getChildren().clear();
        final List<Bugemon> bugedex = this.listener.getBugedex();
        int col = 0, row = 0;
        for (final Bugemon b : bugedex) {
            final VBox vbox = new VBox(3);
            vbox.setAlignment(javafx.geometry.Pos.CENTER);
            final ImageView sprite = new ImageView(new Image(Objects.requireNonNull(getClass().getResource(b.getImagePath())).toExternalForm()));
            sprite.setFitWidth(50);
            sprite.setFitHeight(50);
            final Label nameLabel = new Label(b.getName());
            nameLabel.setStyle("-fx-font-size: 9px;");
            vbox.getChildren().addAll(sprite, nameLabel);
            final StackPane cell = new StackPane(vbox);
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

    /**
     * Handles the logic when a Bugemon in the catalog is clicked.
     * <p>
     * - If already in the team: Removes the Bugemon.<br>
     * - If the species is already in the team: Shows a duplicate warning.<br>
     * - Otherwise: Attempts to add it to the team (showing a size limit warning if full).
     * </p>
     *
     * @param b    the Bugemon instance associated with the cell.
     * @param cell the UI component that was clicked.
     */
    private void handleSelection(final Bugemon b, final StackPane cell) {
        final boolean isCurrentCellSelected = isThisSpecificInstanceInTeam(b);
        final boolean isSpeciesAlreadyInTeam = this.listener.isSelected(b);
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

    /**
     * Updates the visual style of a catalog cell based on its selection status.
     *
     * @param cell the cell UI component.
     * @param b    the Bugemon associated with the cell.
     */
    private void updateCellStyle(final StackPane cell, final Bugemon b) {
        if (isThisSpecificInstanceInTeam(b)) {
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
    private void triggerDuplicateWarning(final StackPane cell, final Bugemon b) {
        cell.setStyle("-fx-background-color: rgba(255, 165, 0, 0.4); -fx-border-color: orange; -fx-border-width: 2; -fx-cursor: wait;");
        final javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(500));
        pause.setOnFinished(e -> updateCellStyle(cell, b));
        pause.play();
    }

    /**
     * Triggers a brief blue flash on the cell to warn that the team has reached its maximum size.
     *
     * @param cell the target cell.
     * @param b    the Bugemon instance.
     */
    private void triggerMaxSizeWarning(final StackPane cell, final Bugemon b) {
        cell.setStyle("-fx-background-color: rgba(0,166,255,0.4); -fx-border-color: #0099ff; -fx-border-width: 2; -fx-cursor: wait;");
        final javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(500));
        pause.setOnFinished(e -> updateCellStyle(cell, b));
        pause.play();
    }

    /**
     * Checks if a specific Bugemon instance is currently part of the active team.
     *
     * @param b the Bugemon to check.
     * @return {@code true} if the instance is in the team, {@code false} otherwise.
     */
    private boolean isThisSpecificInstanceInTeam(final Bugemon b) {
        return this.listener.getCurrentTeam().stream().anyMatch(member -> member == b);
    }


    @Override
    public void initialize(final URL url, final ResourceBundle resourceBundle) {
    }

    @Override
    protected String getTitle() {
        return "Gestion de l'équipe";
    }

    public void setListener(final Listener listener) {
        this.listener = listener;
    }

    public interface Listener {

        /**
         * Confirms the current team composition and proceeds.
         */
        void confirmTeam();

        List<Bugemon> getCurrentTeam();
        List<String> getSavedTeams();

        /**
         * Retrieves the full collection of available Bugemons.
         * * @return a {@code List} of all {@link Bugemon} in the dex.
         */
        List<Bugemon> getBugedex();

        /**
         * Checks if a Bugemon of the same species/type is already selected.
         *
         * @param b the Bugemon to check.
         * @return {@code true} if already selected.
         */
        boolean isSelected(Bugemon b);
        boolean removeBugemon(Bugemon b);
        boolean addBugemon(Bugemon b);
        boolean saveTeam(String trimmed);
        boolean loadTeam(String selectedName);
    }
}