package bugemon.model;



public enum BugemonType {
    FLORA,
    PYRO,
    AQUA,
    LITHO;


    int getEffectivenessAgainst(BugemonType otherType) {
        return 0;
    }
}

