package ulb.models.reward;

/**
 * Visitor interface for targeted rewards.
 * <p>
 * This enables double dispatch so controllers can delegate behavior based on
 * the concrete reward type without using explicit casts.
 * </p>
 */
public interface TargetedRewardVisitor {

    void visit(AttackReward reward);

    void visit(StatReward reward);
}

