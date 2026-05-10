package ulb.models.team;

import com.google.common.collect.ImmutableList;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.repositories.BugemonRepository;
import ulb.utils.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

/**
 * Model class representing a collection of Bugémons belonging to a player or an opponent.
 * <p>
 * This class manages a list of {@link Bugemon} members with a fixed maximum capacity.
 * It handles the core logic for combat state transitions, such as designating the
 * "active" fighter, swapping members when one is defeated (fainted), and restoring
 * the health of the entire group. It also tracks combat participation metrics used
 * for calculating experience point distribution after battles.
 * </p>
 */
public class Team {
    private static final Log LOG = new Log(Team.class);
    private static final int CAPACITY = 6;
    private static final Random RANDOM = new Random();

    public static void setSeed(long seed) {
        RANDOM.setSeed(seed);
    }

    private final String name;
    private String playerId;
    private final List<Bugemon> members;
    private Bugemon activeBugemon;

    /**
     * Constructs a Team with the specified name and player ID.
     *
     * @param name the name of the team
     * @param playerId the ID of the player owning the team
     */
    public Team(final String name) {
        this.name = name;
        this.members = new ArrayList<>();
        this.activeBugemon = null;
        this.playerId = null;
    }

    public Team(final String name, List<Bugemon> bugemonList) {
        if (bugemonList.size() > 6 || bugemonList.isEmpty()) {
            throw new IllegalArgumentException("Une équipe doit contenir entre 1 à 6 bugemons");
        }

        this.name = name;
        this.members = new ArrayList<>();
        this.members.addAll(bugemonList);
        this.activeBugemon = bugemonList.getFirst();
    }

    /**
     * Returns the maximum number of Bugemons that can be placed in a team.
     */
    public static int getCapacity() {
        return CAPACITY;
    }

    /**
     * Adds a Bugémon to the team if the team is not full and the Bugémon is not already in the team.
     * Sets the added Bugémon as active if it's the first one.
     *
     * @param b the Bugémon to add
     * @return true if the Bugémon was successfully added, false otherwise
     */
    public boolean addBugemon(final Bugemon b) {
        if (members.size() >= CAPACITY) {
            LOG.warn("The team has reached max capacity!");
            return false;
        }

        if (members.contains(b)) {
            LOG.warn("The same Bugemon can not be added twice!");
            return false;
        }

        if (activeBugemon == null) {
            activeBugemon = b;
        }

        members.add(b);
        return true;
    }

    /**
     * Removes a Bugémon from the team if it is present.
     * If the removed Bugémon was active, switches to a random alive Bugémon.
     *
     * @param b the Bugémon to remove
     * @return true if the Bugémon was successfully removed, false otherwise
     */
    public boolean removeBugemon(final Bugemon b) {
        if (!members.contains(b)) {
            LOG.warn("This Bugemon is not in the team!");
            return false;
        }

        members.remove(b);
        if (b.equals(activeBugemon)) {
            this.activeBugemon = null;
            switchToRandomAlive();
        }

        return true;
    }

    /**
     * Checks if the team has any alive Bugémons.
     *
     * @return true if at least one Bugémon is alive, false otherwise
     */
    public boolean hasAliveBugemon() {
        for (Bugemon b : members) {
            if (b.isAlive()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Switches the active Bugémon to a random alive Bugémon from the team.
     * Excludes the current active Bugémon if it is alive.
     *
     * @return the new active Bugémon, or null if no alive Bugémons are available
     */
    public Bugemon switchToRandomAlive() {
      if (!hasAliveBugemon()) {
            return null;
        }
        List<Bugemon> aliveMembers = new ArrayList<>();
        for (Bugemon b : members) {
            if (b.isAlive() && b != this.activeBugemon) {
                aliveMembers.add(b);
            }
        }
        this.activeBugemon = aliveMembers.get(RANDOM.nextInt(aliveMembers.size()));
        return this.activeBugemon;
    }


    /**
     * Restores full HP to all Bugémons in the team.
     */
    public void restoreFullHP() {
        for (Bugemon b : this.members) {
            b.restoreFullHP();
        }
    }

    /**
     * Resets the combat participation flag for all Bugémons in the team.
     */
    public void resetCombatParticipationForAll(){
        for(Bugemon b : members) b.resetCombatParticipation();
    }

    /**
     * Checks if the team contains the specified Bugémon.
     *
     * @param b the Bugémon to check
     * @return true if the Bugémon is in the team, false otherwise
     */
    public boolean teamContains(final Bugemon b) {
        return this.members.contains(b);
    }

    /**
     * Returns a stream of the team's Bugémons.
     *
     * @return a stream of Bugémons
     */
    public Stream<Bugemon> stream() {
        return members.stream();
    }

    /**
     * Retrieves the name of the team.
     *
     * @return the team name
     */
    public String getName() {
        return this.name;
    }

    /**
     * Retrieves the name of the active Bugémon.
     *
     * @return the name of the active Bugémon
     */
    public String getNameBugemon(){ return this.activeBugemon.getName();}

    /**
     * Retrieves the current number of Bugémons in the team.
     *
     * @return the current size of the team
     */
    public int getCurrentSize() {
        return this.members.size();
    }

    /**
     * Retrieves an unmodifiable list of the team's members.
     *
     * @return the list of team members
     */
    public List<Bugemon> getMembers() {
        return Collections.unmodifiableList(this.members);
    }


    /**
     * Retrieves the currently active Bugémon.
     *
     * @return the active Bugémon
     */
    public Bugemon getActiveBugemon() {
        return this.activeBugemon;
    }

    /**
     * Retrieves the move set of the active Bugémon.
     *
     * @return the list of attacks of the active Bugémon
     */
    public List<Attack> getPlayerAttacks() {
        return this.activeBugemon.getMoveSet();
    }

    /**
     * Sets the active Bugémon if it is alive and in the team.
     *
     * @param bugemon the Bugémon to set as active
     */
    public void setActiveBugemon(final Bugemon bugemon) {
        if (bugemon != null && bugemon.isAlive() && members.contains(bugemon)) {
            activeBugemon = bugemon;
        }
    }

    /**
     * Checks if the team is empty.
     *
     * @return true if the team has no members, false otherwise
     */
    public boolean isEmpty() {
        return members.isEmpty();
    }

    /**
     * Counts the number of Bugémons that have participated in combat.
     *
     * @return the number of participating Bugémons
     */
    public int getParticipatedNumber() {
        int total = 0;
        for (Bugemon b : members) {
            if (b != null && b.hasParticipated()) {
                    total++;
                }

        }
        return total;
    }

    public static Team of(SavedTeam savedTeam, BugemonRepository bugemonRepository) {
        var team = new Team(savedTeam.name());
        for (var id : savedTeam.bugemonIds()) {
            team.addBugemon(bugemonRepository.getByID(id));
        }
        return team;
    }

    public SavedTeam toSavedTeam(String name) {
        return new SavedTeam(name, getMembers().stream().map(Bugemon::getId).collect(ImmutableList.toImmutableList()));
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }
}
