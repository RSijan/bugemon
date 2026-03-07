package ulb.models;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class Team {
    private String name;
    private List<Bugemon> bugemons = new ArrayList<>();
    private Bugemon activeBugemon;

    public Team(){
        this.name = "defaultTeam";
    }

    public Team(String name){
        this();
        this.name = name;
    }

    public String getName(){
        return name;
    }

    // If there's a bugemon alive on the team
    public boolean hasAliveBugemon() {
        for (Bugemon b : bugemons) {
            if (b != null && b.isAlive())
                return true;
        }
        return false;
    }

    // Returns the Bugemon currently active(front)
    public Bugemon getActiveBugemon() {
        if (activeBugemon == null || !activeBugemon.isAlive()) {
            return switchToRandomAlive();
        }
        return activeBugemon;
    }

    // Switches activeBugemon to a random one (we already check if there's an bugemon alive)
    public Bugemon switchToRandomAlive() {
        for (Bugemon b : bugemons) {
            if (b != null && b.isAlive()) {
                activeBugemon = b;
                return activeBugemon;
            }
        }
        activeBugemon = null;
        return null;
    }

    public void addBugemon(Bugemon bugemon){
        bugemons.add(bugemon);
    }

    public void removeBugemon() {
        if (!bugemons.isEmpty()) {
            bugemons.remove(0);
        }
    }

    public Stream<Bugemon> stream() {
        return bugemons.stream();
    }
}
