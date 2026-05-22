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

    void nextStep();

    void startNewGame();

    void editTeams();

    void addBugemon();

    void returnTitleScreen();

    void playOnline();

    void lobbyScreen(String ip, int port);

    void quit();

    void selectTeam();

    void openTeamManagement();

    void startCombat(Team playerTeam, Team enemyTeam);

    void startNetworkCombat(Team playerTeam, Team enemyTeam, long seed, String opponentId);

    void resetCombatEngine();

    void onCombatFinished(boolean playerWon);

    void playerWonGame();

    void handleBugemonLevelUpRewards();

    void handleSessionCancelled();

    public void handleApplicationClose();

    void playerLostGame();

    int getFloorNumber();

    void accessSkillTree();

    Room getRoom();

    void openBugedex();

    void onlineTeamSelection(String opponentId);

    boolean isNetworkCombat();

    boolean isShuttingDown();
}
