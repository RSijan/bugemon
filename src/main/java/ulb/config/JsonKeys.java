package ulb.config;

public final class JsonKeys {

    private JsonKeys() {}

    // Common
    public static final String ID = "id";
    public static final String NAME = "nom";
    public static final String DESCRIPTION = "description";
    public static final String TYPE = "type";

    // Attack
    public static final String ATTACKS = "attaques";
    public static final String POWER = "puissance";
    public static final String EFFECTS = "effets";

    // Effects
    public static final String EFFECT = "effet";
    public static final String TARGET = "cible";
    public static final String VALUE = "valeur";
    public static final String STAT = "stat";
    public static final String MODIFIER = "modificateur";
    public static final String DURATION = "duree";

    // Bugemon
    public static final String BUGEMONS = "bugemons";
    public static final String STATS = "stats";
    public static final String HP = "pv";
    public static final String ATTACK = "attaque";
    public static final String DEFENSE = "defense";
    public static final String INITIATIVE = "initiative";
    public static final String SPRITE = "sprite";
    public static final String STARTER = "starter";

    //GameObject
    public static final String OBJECTS = "objets";
    public static final String CATEGORY = "categorie";
    public static final String STARTING_INVENTORY = "inventaire_depart";

    // Skill tree
    public static final String SKILL_TREE = "skill_tree";
    public static final String NODES = "nodes";
    public static final String POSITION = "position";
    public static final String X = "x";
    public static final String Y = "y";
    public static final String COST = "cout";
    public static final String MAX_LEVEL = "max_niveau";
    public static final String UNLOCKED = "deverrouille";
    public static final String PREREQUISITES = "prerequis";
}