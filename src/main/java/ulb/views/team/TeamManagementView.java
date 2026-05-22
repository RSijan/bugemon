package ulb.views.team;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import ulb.config.Config;
import ulb.models.bugemon.Bugemon;
import ulb.views.View;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * View responsible for the team management interface.
 * This view allows players to select Bugemons from their collection (Bugedex)
 * to form a team of up to 6 members. It delegates logic to specialized managers
 * for grid rendering and dialogs to ensure better separation of responsibilities.
 */
public class TeamManagementView extends View implements Initializable, CatalogRenderer.CatalogInteractionListener {

    private Listener listener;
    private TeamDialogManager dialogManager;
    private final ActiveTeamRenderer activeTeamRenderer;
    private final CatalogRenderer catalogRenderer;

    @FXML private GridPane teamGrid;
    @FXML private GridPane availableGrid;
    @FXML private Button continueButton;
    @FXML private Button titleScreenButton;
    @FXML private Button saveButton;
    @FXML private Button loadButton;

    public TeamManagementView() throws IOException {
        super(Config.TEAM_MANAGEMENT_FXML_PATH);

        this.activeTeamRenderer = new ActiveTeamRenderer(teamGrid);
        this.catalogRenderer = new CatalogRenderer(availableGrid, this);
    }

    public void reset() {
        activeTeamRenderer.render(listener.getCurrentTeam());
        catalogRenderer.render(listener.getBugedex());
    }

    /**
     * Handles the logic when a Bugemon in the catalog is clicked.
     */
    @Override
    public void onBugemonClicked(Bugemon b, StackPane cell) {
        final boolean isCurrentCellSelected = isInstanceInTeam(b);
        final boolean isSpeciesAlreadyInTeam = listener.isSelected(b);

        if (isCurrentCellSelected) {
            // This specific bugemon is selected, we remove it
            if (listener.removeBugemon(b)) {
                activeTeamRenderer.render(listener.getCurrentTeam());
                catalogRenderer.updateCellStyle(cell, b);
            }
        } else if (isSpeciesAlreadyInTeam) {
            // A bugemon of the same species is already selected, we trigger a visual feedback
            catalogRenderer.triggerDuplicateWarning(cell, b);
        } else {
            // None of the cases above, we try to add the bugemon
            if (listener.addBugemon(b)) {
                activeTeamRenderer.render(listener.getCurrentTeam());
                catalogRenderer.updateCellStyle(cell, b);
            } else {
                // If the add has failed
                catalogRenderer.triggerMaxSizeWarning(cell, b);
            }
        }
    }

    @Override
    public boolean isInstanceInTeam(Bugemon b) {
        return listener != null && listener.getCurrentTeam().stream().anyMatch(member -> member == b);
    }

    public void setManagementButtonsVisible(boolean visible) {
        this.loadButton.setVisible(visible);
        this.loadButton.setManaged(visible);
        this.continueButton.setVisible(visible);
        this.continueButton.setManaged(visible);
    }

    public void setPersistenceButtonsVisible(boolean visible) {
        this.saveButton.setVisible(visible);
        this.saveButton.setManaged(visible);
        this.loadButton.setVisible(visible);
        this.loadButton.setManaged(visible);
    }

    public void setContinueButtonText(String text) {
        this.continueButton.setText(text);
    }

    public void setContinueButtonEnabled(boolean enabled) {
        this.continueButton.setDisable(!enabled);
    }

    public void setManagementContinueButtonVisible(boolean visible){
        this.continueButton.setVisible(visible);
        this.continueButton.setManaged(visible);
    }

    @Override
    public void initialize(final URL url, final ResourceBundle resourceBundle) {
        this.continueButton.setOnAction(e -> {
            if (listener != null) listener.confirmTeam();
        });
        this.titleScreenButton.setOnAction(e -> {
            if (listener != null) listener.returnTitleScreen();
        });
        this.saveButton.setOnAction(e -> {
            if (dialogManager != null) dialogManager.showSaveDialog();
        });
        this.loadButton.setOnAction(e -> {
            if (dialogManager != null) dialogManager.showLoadDialog();
        });
    }

    @Override
    protected String getTitle() {
        return "Gestion de l'équipe";
    }

    public void setListener(final Listener listener) {
        this.listener = listener;
        // Instantiating the dialog manager here as it requires a fully injected listener
        this.dialogManager = new TeamDialogManager(listener, this::reset);
    }

    public interface Listener {
        void returnTitleScreen();
        void confirmTeam();
        List<Bugemon> getCurrentTeam();
        List<String> getSavedTeams();
        Map<Bugemon, Boolean> getBugedex();
        boolean isSelected(Bugemon b);
        boolean removeBugemon(Bugemon b);
        boolean addBugemon(Bugemon b);
        boolean saveTeam(String name);
        boolean loadTeam(String name);
    }
}