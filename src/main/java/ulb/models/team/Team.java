package ulb.models.team;

import ulb.models.bugemon.Bugemon;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Team {
    private static final int CAPACITY = 6;
    private String name;
    private List<Bugemon> members;
    private Bugemon activeBugemon;

    Team(String name) {
        this.name = name;
        this.members = new ArrayList<>();
        this.activeBugemon = null;
    }

    public boolean addBugemon(Bugemon b) {
        /**
         * @param A bugemon
         * Adds a bugemon to the team
         * @returns A boolean indicating if the bugemon has been successfully added or not
         */

        if (members.size() >= CAPACITY ) {
            System.out.println("The team has reached max capacity!");
            return false;
        }

        if (members.contains(b)) {
            System.out.println("The same Bugemon can not be added twice!");
            return false;
        }

        if (activeBugemon == null) { activeBugemon = b; }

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
            System.out.println("This Bugemon is not in the team!");
            return false;
        }

        members.remove(b);

        if (b.equals(activeBugemon)) {
            this.activeBugemon = null;
            Random random = new Random();
            switchToRandomAlive(random);
        }

        return true;
    }

    public boolean hasAliveBugemon() {
        for (Bugemon b : members) {
            if (b.isAlive()) { return true; }
        }
        return false;
    }

    public Bugemon switchToRandomAlive(Random random) {
        /**
         * @param A random seed
         * Switch to a random bugemon alive upon the death of the active bugemon
         * @returns A random alive bugemon, or null if all bugemons are dead
         */

        if (!hasAliveBugemon()) { return null; }

        List<Bugemon> aliveMembers = new ArrayList<>();
        for (Bugemon b : members) {
            if (b.isAlive() && b != this.activeBugemon) { aliveMembers.add(b); }
        }

        this.activeBugemon = aliveMembers.get(random.nextInt(aliveMembers.size()));

        return this.activeBugemon;
    }

    public String        getName()               { return this.name; }
    public int           getCurrentSize()        { return this.members.size(); }
    public List<Bugemon> getMembers()            { return this.members; }
    public Bugemon       getActiveBugemon()      { return this.activeBugemon; }
    public boolean       teamContains(Bugemon b) { return this.members.contains(b); }
}
