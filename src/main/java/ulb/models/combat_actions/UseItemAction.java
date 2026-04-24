package ulb.models.combat_actions;

import ulb.models.bugemon.Bugemon;
import ulb.models.combat.CombatLogger;
import ulb.models.gameobject.GameObject;
import ulb.models.gameobject.Inventory;

/**
 * Encapsulates the use of an inventory item during combat.
 * Handles the consumption of the item and the application of its effects on the target Bugemon.
 */
public class UseItemAction implements CombatAction {
    private final Inventory inventory;
    private final GameObject item;
    private final Bugemon attacker;
    private final Bugemon defender;
    private final CombatLogger logger;

    public UseItemAction(Inventory inventory, GameObject item, Bugemon attacker, Bugemon defender, CombatLogger logger) {
        this.inventory = inventory;
        this.item = item;
        this.attacker = attacker;
        this.defender = defender;
        this.logger = logger;
    }

    /**
     * Executes the item usage, consuming it from the inventory and applying its effects.
     */
    @Override
    public void process() {
        inventory.useGameObject(item, attacker, defender);
        logger.logItem(attacker, defender, item);
        logger.logEffect(attacker, defender, item.getEffect());
    }
}