package ulb.models.bugedex;

/**
 * Immutable base stats for a Bugemon entry in the master list.
 *
 * @param hp max health points
 * @param attack attack stat
 * @param defense defense stat
 * @param initiative initiative/speed stat
 */
public record BugemonStats(int hp, int attack, int defense, int initiative) {}
