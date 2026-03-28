package ulb.controllers;

import com.google.inject.ImplementedBy;
import ulb.models.team.Team;

@ImplementedBy(MetaController.class)
public interface IMetaController {
    void switchScene(Scenes scene);

    void nextStep() throws Exception;

    void showFloorNumber();
    void showMenuGame();


    void startNewGame();

    void quit();

    void selectTeam();

    void startCombat(Team playerTeam, Team enemyTeam) throws Exception;

    void resetCombatEngine();

    void onCombatFinished() throws Exception;

    boolean playerWonLastCombat();

    void playerWonGame();

    void playerLostGame();

    String getFloorName();
}
