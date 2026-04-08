package ulb.controllers;

import com.google.inject.ImplementedBy;
import ulb.models.team.Team;
import ulb.models.tower.Room;
/**
 * Interface defining the high-level navigation and state management for the entire application.
 * <p>
 * The MetaController serves as the central hub for the "Mediator" pattern, coordinating
 * transitions between different game states (such as combat, exploration, and menus).
 * It abstracts the logic for scene switching and global game flow, allowing individual
 * controllers to request transitions without being tightly coupled to one another.
 * </p>
 */
@ImplementedBy(MetaController.class)
public interface IMetaController {

    void switchScene(Scenes scene);
    void nextStep() throws Exception;
    void startNewGame();
    void addBugemon();
    void returnTitleScreen();
    void quit();
    void selectTeam();
    void startCombat(Team playerTeam, Team enemyTeam) throws Exception;
    void resetCombatEngine();
    void onCombatFinished(boolean playerWon) throws Exception;
    void playerWonGame();
    void handleBugemonLevelUpRewards();
    void playerLostGame();
    int getFloorNumber();
    Room getRoom();
}
