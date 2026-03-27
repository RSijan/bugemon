package ulb.models.combat;

import ulb.models.team.Team;

public class CombatResult {
    private Team winningTeam;
    private Team losingTeam;

    public CombatResult(Team winningTeam, Team losingTeam) {
        this.winningTeam = winningTeam;
        this.losingTeam = losingTeam;
    }
    
    public boolean hasPlayerWon(Team playerTeam) {
        return playerTeam.equals(winningTeam);
    }
    
    public Team getWinningTeam() {
        return winningTeam;
    }

    public Team getLosingTeam() {
        return losingTeam;
    }


    public void setWinningTeam(Team winningTeam) {
        this.winningTeam = winningTeam;
    }
    public void setLosingTeam(Team losingTeam) {
        this.losingTeam = losingTeam;
    }
}
