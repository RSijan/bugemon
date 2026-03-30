package ulb.controllers;

import com.google.inject.ImplementedBy;
import ulb.models.team.Team;
import ulb.models.tower.Room;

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

    boolean playerWonLastCombat();

    void playerWonGame();

    void handleBugemonLevelUpRewards();

    void playerLostGame();

    int getFloorNumber();

    Room getRoom();
}
