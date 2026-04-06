package ulb.models;

public enum Type {

    FLORA, PYRO, AQUA, LITHO;
    private static final float BONUS_FACTOR_DAMAGE = 1.5f;
    private static final float MALUS_FACTOR_DAMAGE = 0.75f;
    private static final float DEFAULT_FACTOR_DAMAGE = 1f;

    public float effectivenessAgainst(Type other) {
        switch(this) {
            case FLORA:
                if (other == AQUA)
                    return BONUS_FACTOR_DAMAGE;
                if (other == LITHO)
                    return MALUS_FACTOR_DAMAGE;
                break;
            case AQUA:
                if (other == PYRO)
                    return BONUS_FACTOR_DAMAGE;
                if (other == FLORA)
                    return MALUS_FACTOR_DAMAGE;
                break;
            case PYRO:
                if (other == LITHO)
                    return BONUS_FACTOR_DAMAGE;
                if (other == AQUA)
                    return MALUS_FACTOR_DAMAGE;
                break;
            case LITHO:
                if (other == FLORA)
                    return BONUS_FACTOR_DAMAGE;
                if (other == PYRO)
                    return MALUS_FACTOR_DAMAGE;
                break;
        }
        return DEFAULT_FACTOR_DAMAGE;
    }
}
