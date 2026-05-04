package ulb.services.network;

import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.combat.CombatLogger;
import ulb.models.combat.EffectProcessor;
import ulb.models.combat_actions.*;
import ulb.models.gameobject.GameObject;
import ulb.models.gameobject.Inventory;
import ulb.models.team.Team;
import ulb.network.messages.dto.CombatActionDTO;
import ulb.network.messages.combat.CombatActionMessage;
import ulb.repositories.AttackRepository;
import ulb.repositories.GameObjectRepository;
import ulb.services.PassiveSkillService;

/**
 * Service responsible for converting network messages into executable combat actions.
 */
public class CombatActionRetriever {

    private final CombatLogger logger;
    private final EffectProcessor effectProcessor;
    private final PassiveSkillService passiveSkillService;
    private final AttackRepository attackRepo;
    private final GameObjectRepository itemRepo;

    /**
     * Constructs a CombatActionRetriever with the necessary dependencies.
     *
     * @param logger              the combat logger
     * @param effectProcessor     the processor handling combat effects
     * @param passiveSkillService the service providing passive skills
     * @param attackRepo          the repository to fetch attack data
     * @param itemRepo            the repository to fetch item data
     */
    public CombatActionRetriever(CombatLogger logger, EffectProcessor effectProcessor, PassiveSkillService passiveSkillService,
                                 AttackRepository attackRepo, GameObjectRepository itemRepo) {
        this.logger = logger;
        this.effectProcessor = effectProcessor;
        this.passiveSkillService = passiveSkillService;
        this.attackRepo = attackRepo;
        this.itemRepo = itemRepo;
    }

    /**
     * Converts a {@link CombatActionMessage} received from the network into a ready-to-execute
     * {@link CombatAction}, resolving all IDs against the local model state.
     *
     * @param msg                    the network message containing the combat action DTO
     * @param myTeam                 the local player's team
     * @param opponentTeam           the opponent's team
     * @param isLocalPlayerAttacking true if the local player is the one attacking, false otherwise
     * @return the instantiated {@link CombatAction} ready to be processed
     * @throws IllegalArgumentException if the action type is unknown or an entity cannot be found
     */
    public CombatAction retrieveCombatActionFromMessage(CombatActionMessage msg, Team myTeam, Team opponentTeam,
                                                        boolean isLocalPlayerAttacking) {

        CombatActionDTO dto = msg.getCombatAction();

        switch (dto.getActionType()) {

            case ATTACK: {
                Bugemon attacker = requireBugemon(dto.getSourceId(), myTeam, opponentTeam);
                Bugemon target   = requireBugemon(dto.getTargetId(), myTeam, opponentTeam);
                Attack attack    = attackRepo.findById(dto.getSpecificActionId());
                Team attackerTeam = isLocalPlayerAttacking ? myTeam : opponentTeam;
                CombatContext combatContext = new CombatContext(passiveSkillService, logger, effectProcessor);
                return new AttackAction(attacker, target, attack, isLocalPlayerAttacking, combatContext,
                         attackerTeam);
            }

            case SWITCH: {
                Bugemon incomingBugemon = requireBugemon(dto.getSourceId(), myTeam, opponentTeam);
                Team teamToSwitch = isLocalPlayerAttacking ? myTeam : opponentTeam;

                return new SwitchAction(teamToSwitch, incomingBugemon, logger);
            }

            case USE_ITEM: {
                Bugemon attacker = requireBugemon(dto.getSourceId(), myTeam, opponentTeam);
                Bugemon target   = requireBugemon(dto.getTargetId(), myTeam, opponentTeam);
                GameObject item  = itemRepo.findById(dto.getSpecificActionId());
                Inventory inventory = new Inventory();

                return new UseItemAction(inventory, item, attacker, target, logger);
            }

            default:
                throw new IllegalArgumentException("Type d'action inconnu : " + dto.getActionType());
        }
    }

    /**
     * Finds a Bugemon by its ID within the provided teams.
     *
     * @param bugemonId the unique identifier of the Bugemon to find
     * @param t1        the first team to search in
     * @param t2        the second team to search in
     * @return the found {@link Bugemon}
     * @throws IllegalArgumentException if the Bugemon cannot be found in either team
     */
    private Bugemon requireBugemon(String bugemonId, Team t1, Team t2) {
        for (Bugemon b : t1.getMembers()) if (b.getId().equals(bugemonId)) return b;
        for (Bugemon b : t2.getMembers()) if (b.getId().equals(bugemonId)) return b;
        throw new IllegalArgumentException("Bugemon introuvable pour l'ID : " + bugemonId);
    }
}