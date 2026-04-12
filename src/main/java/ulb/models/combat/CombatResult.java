package ulb.models.combat;

import ulb.models.team.Team;

/**
 * Stores the winning and losing teams at the end of a combat.
 */
public class CombatResult {

    private Team winningTeam;
    private Team losingTeam;

    /**
     * Creates a combat result with both teams.
     *
     * @param winningTeam team that won the combat
     * @param losingTeam  team that lost the combat
     */
    public CombatResult(final Team winningTeam, final Team losingTeam) {
        this.winningTeam = winningTeam;
        this.losingTeam = losingTeam;
    }

    /**
     * Checks whether the given team is the winner.
     *
     * @param playerTeam team to check
     * @return {@code true} if the given team is the winning team
     */
    public boolean hasPlayerWon(final Team playerTeam) {
        return playerTeam.equals(winningTeam);
    }

    /**
     * Returns the winning team.
     *
     * @return winning team
     */
    public Team getWinningTeam() {
        return winningTeam;
    }

    /**
     * Sets the winning team.
     *
     * @param winningTeam team that won
     */
    public void setWinningTeam(final Team winningTeam) {
        this.winningTeam = winningTeam;
    }

    /**
     * Returns the losing team.
     *
     * @return losing team
     */
    public Team getLosingTeam() {
        return losingTeam;
    }

    /**
     * Sets the losing team.
     *
     * @param losingTeam team that lost
     */
    public void setLosingTeam(final Team losingTeam) {
        this.losingTeam = losingTeam;
    }
}
