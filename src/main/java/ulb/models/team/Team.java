package ulb.models.team;

import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.utils.Log;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

public class Team {

    private static final int CAPACITY = 6;
    private String name;
    private List<Bugemon> members;
    private Bugemon activeBugemon;

    public Team(String name) {
        this.name = name;
        this.members = new ArrayList<>();
        this.activeBugemon = null;
    }

    public Team(String name, List<Bugemon> bugemons) {
        this(name);
        if (bugemons != null) {
            for (Bugemon b : bugemons) {
                this.addBugemon(b);
            }
        }
    }

    public boolean addBugemon(Bugemon b) {
        /**
         * @param A bugemon
         * Adds a bugemon to the team
         * @returns A boolean indicating if the bugemon has been successfully added or not
         */
        if (members.size() >= CAPACITY) {
            Log.warn("The team has reached max capacity!");
            return false;
        }
        if (members.contains(b)) {
            Log.warn("The same Bugemon can not be added twice!");
            return false;
        }
        if (activeBugemon == null) {
            activeBugemon = b;
        }
        members.add(b);
        return true;
    }

    public boolean removeBugemon(Bugemon b) {
        /**
         * @param A bugemon
         * Removes a bugemon from the team
         * @returns A boolean indicating if the bugemon has been successfully removed or not
         */
        if (!members.contains(b)) {
            Log.warn("This Bugemon is not in the team!");
            return false;
        }
        members.remove(b);
        if (b.equals(activeBugemon)) {
            this.activeBugemon = null;
            switchToRandomAlive();
        }
        return true;
    }

    public boolean hasAliveBugemon() {
        for (Bugemon b : members) {
            if (b.isAlive()) {
                return true;
            }
        }
        return false;
    }

    public Bugemon switchToRandomAlive() {
        /**
         * @param A random seed
         * Switch to a random bugemon alive upon the death of the active bugemon
         * @returns A random alive bugemon, or null if all bugemons are dead
         */
        if (!hasAliveBugemon()) {
            return null;
        }
        List<Bugemon> aliveMembers = new ArrayList<>();
        for (Bugemon b : members) {
            if (b.isAlive() && b != this.activeBugemon) {
                aliveMembers.add(b);
            }
        }
        Random random = new Random();
        this.activeBugemon = aliveMembers.get(random.nextInt(aliveMembers.size()));
        return this.activeBugemon;
    }

    public void restoreFullHP() {
        for (Bugemon b : this.members) {
            b.restoreFullHP();
        }
    }

    public void reset() {
        this.members.clear();
        this.activeBugemon = null;
    }

    public void resetCombatParticipationForAll(){
        for(Bugemon b : members) b.resetCombatParticipation();
    }

    public boolean teamContains(Bugemon b) {
        return this.members.contains(b);
    }

    public Stream<Bugemon> stream() {
        return members.stream();
    }

    public String getName() {
        return this.name;
    }

    public String getNameBugemon(){ return this.activeBugemon.getName();}

    public int getCurrentSize() {
        return this.members.size();
    }

    public List<Bugemon> getMembers() {
        return Collections.unmodifiableList(this.members);
    }


    public Bugemon getActiveBugemon() {
        return this.activeBugemon;
    }

    public List<Attack> getPlayerAttacks() {
        return this.activeBugemon.getMoveSet();
    }

    public void setActiveBugemon(Bugemon bugemon) {
        if (bugemon != null && bugemon.isAlive() && members.contains(bugemon)) {
            activeBugemon = bugemon;
        }
    }

    public boolean isEmpty() {
        return members.isEmpty();
    }

    public int getParticipatedNumber() {
        int total = 0;
        for (Bugemon b : members) {
            if (b != null) {
                if (b.hasParticipated() == true) {
                    total++;
                }
            }
        }
        return total;
    }
}
