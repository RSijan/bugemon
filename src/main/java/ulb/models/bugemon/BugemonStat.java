package ulb.models.bugemon;

/**
 * Handles a specific stat of a Bugemon
 * Distinguish the base stat value from the current stat value
 */
public class BugemonStat {
    private int permanentValue;
    private int currentValue;

    public BugemonStat(int initialValue) {
        this.permanentValue = verifyValue(initialValue);
        this.currentValue = this.permanentValue;
    }

    /**
     * Increases or decreases the stat value permanently
     */
    public void boostPermanently(int amount) {
        this.permanentValue = verifyValue(this.permanentValue + amount);
        this.currentValue = verifyValue(this.currentValue + amount);
    }

    /**
     * Increases or decreases the stat value temporarily
     */
    public void boostTemporarily(int amount) {
        this.currentValue = verifyValue(this.currentValue + amount);
    }

    /**
     * Reset the current stat value to its base one
     */
    public void resetToPermanent() {
        this.currentValue = this.permanentValue;
    }

    public int getPermanentValue() {
        return permanentValue;
    }

    public int getCurrentValue() {
        return currentValue;
    }

    /**
     * Makes sure that the value is not negative
     */
    private int verifyValue(int value) {
        return Math.max(value, 0);
    }
}