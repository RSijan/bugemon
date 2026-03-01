package team.model;

import bugemon.model.Bugemon;

import java.util.ArrayList;
import java.util.List;

public class Team {
    private static final int CAPACITY = 6;
    private String name;
    private List<Bugemon> members;

    Team(String name) {
        this.name = name;
        this.members = new ArrayList<>();
    }

    boolean addBugemon(Bugemon b) {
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

        members.add(b);
        return true;
    }

    boolean removeBugemon(Bugemon b) {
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
        return true;
    }

    String  getName()        { return this.name; }
    int     getCurrentSize() { return this.members.size(); }

    boolean teamContains(Bugemon b) { return this.members.contains(b); }
}
